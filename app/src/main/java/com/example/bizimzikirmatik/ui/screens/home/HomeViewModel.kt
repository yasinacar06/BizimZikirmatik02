package com.example.bizimzikirmatik.ui.screens.home

import android.annotation.SuppressLint
import android.content.Context
import android.location.Geocoder
import android.content.pm.PackageManager
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.bizimzikirmatik.data.model.User
import com.example.bizimzikirmatik.data.remote.PrayerApiService
import com.example.bizimzikirmatik.data.remote.Timings
import com.example.bizimzikirmatik.domain.repository.AuthRepository
import com.example.bizimzikirmatik.util.NotificationHelper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.tasks.await
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

data class PrayerTimes(
    val imsak: String,
    val ogle: String,
    val ikindi: String,
    val aksam: String,
    val yatsi: String,
    val nextPrayerName: String,
    val nextPrayerTime: String,
    val remainingTime: String
)

data class UserPrayer(
    val id: String = "",
    val userName: String = "",
    val content: String = "",
    val timestamp: Long = 0
)

object LocationStateHolder {
    private val _prayerTimes = MutableStateFlow<PrayerTimes?>(null)
    val prayerTimes: StateFlow<PrayerTimes?> = _prayerTimes.asStateFlow()

    private val _currentLocationName = MutableStateFlow("Konum aranıyor...")
    val currentLocationName: StateFlow<String> = _currentLocationName.asStateFlow()

    private var lastLocationFetchTime: Long = 0
    private const val LOCATION_REFRESH_INTERVAL = 30 * 60 * 1000L

    fun updatePrayerTimes(times: PrayerTimes) {
        _prayerTimes.value = times
    }

    fun updateRemainingTime(remaining: String) {
        val current = _prayerTimes.value
        if (current != null && current.remainingTime != remaining) {
            _prayerTimes.value = current.copy(remainingTime = remaining)
        }
    }

    fun updateLocationName(name: String) {
        _currentLocationName.value = name
    }

    fun shouldRefresh(): Boolean {
        val currentTime = System.currentTimeMillis()
        return _prayerTimes.value == null || (currentTime - lastLocationFetchTime >= LOCATION_REFRESH_INTERVAL)
    }

    fun markRefreshed() {
        lastLocationFetchTime = System.currentTimeMillis()
    }
}

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val firestore: FirebaseFirestore,
    private val prayerApiService: PrayerApiService,
    @ApplicationContext private val context: Context
) : ViewModel() {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    val prayerTimes: StateFlow<PrayerTimes?> = LocationStateHolder.prayerTimes
    val currentLocationName: StateFlow<String> = LocationStateHolder.currentLocationName

    val users: StateFlow<List<User>> = authRepository.getAllUsers()
        .catch { emit(emptyList()) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val userPrayers: StateFlow<List<UserPrayer>> = callbackFlow {
        val subscription = firestore.collection("prayers")
            .orderBy("timestamp", Query.Direction.DESCENDING)
            .limit(5)
            .addSnapshotListener { snapshot, error ->
                if (error != null) return@addSnapshotListener
                if (snapshot != null) {
                    val newPrayers = snapshot.toObjects(UserPrayer::class.java)
                    if (newPrayers.isNotEmpty()) {
                        val latest = newPrayers.first()
                        val lastKnownId = context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                            .getString("last_prayer_id", "")
                            
                        if (lastKnownId != latest.id && latest.userName != (authRepository.currentUser?.name ?: "")) {
                            NotificationHelper.showNotification(
                                context,
                                "Yeni Bir Dua Paylaşıldı",
                                "${latest.userName}: ${latest.content}"
                            )
                            context.getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
                                .edit().putString("last_prayer_id", latest.id).apply()
                        }
                    }
                    trySend(newPrayers)
                }
            }
        awaitClose { subscription.remove() }
    }.catch { emit(emptyList()) }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    private var backgroundJob: Job? = null

    init {
        startBackgroundUpdates()
    }

    private fun startBackgroundUpdates() {
        backgroundJob?.cancel()
        backgroundJob = viewModelScope.launch {
            // Saniyelik geri sayım döngüsü (Arka planda hesaplanır)
            launch(Dispatchers.Default) {
                while (isActive) {
                    prayerTimes.value?.let { current ->
                        val remaining = calculateRemainingTime(current.nextPrayerTime)
                        withContext(Dispatchers.Main) {
                            LocationStateHolder.updateRemainingTime(remaining)
                        }
                    }
                    delay(1000)
                }
            }

            // Periyodik konum güncelleme
            launch {
                while (isActive) {
                    if (LocationStateHolder.shouldRefresh()) {
                        fetchLocationAndPrayers()
                    }
                    delay(60000)
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private suspend fun fetchLocationAndPrayers() {
        // Tüm işlemi IO thread'ine taşıyarak Main Thread'i serbest bırakıyoruz
        withContext(Dispatchers.IO) {
            try {
                if (ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                    LocationStateHolder.updateLocationName("Konum izni gerekli")
                    return@withContext
                }

                // Konum alırken zamanaşımı ekle (5 saniye)
                val location = withTimeoutOrNull(5000) {
                    fusedLocationClient.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, null).await()
                }

                if (location != null) {
                    val geocoder = Geocoder(context, Locale.getDefault())
                    val addresses = try {
                        geocoder.getFromLocation(location.latitude, location.longitude, 1)
                    } catch (e: Exception) { null }
                    
                    val cityName = addresses?.firstOrNull()?.let { 
                        "${it.adminArea ?: ""}/${it.subAdminArea ?: ""}" 
                    } ?: "Bilinmeyen Konum"
                    
                    LocationStateHolder.updateLocationName(cityName)

                    val response = prayerApiService.getTimings(location.latitude, location.longitude)
                    val timings = response.data.timings
                    val now = Calendar.getInstance()
                    val nextPrayer = findNextPrayer(timings, now)
                    
                    withContext(Dispatchers.Main) {
                        LocationStateHolder.updatePrayerTimes(
                            PrayerTimes(
                                imsak = timings.Imsak,
                                ogle = timings.Dhuhr,
                                ikindi = timings.Asr,
                                aksam = timings.Maghrib,
                                yatsi = timings.Isha,
                                nextPrayerName = nextPrayer.first,
                                nextPrayerTime = nextPrayer.second,
                                remainingTime = calculateRemainingTime(nextPrayer.second)
                            )
                        )
                        LocationStateHolder.markRefreshed()
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun findNextPrayer(timings: Timings, now: Calendar): Pair<String, String> {
        val prayerList = listOf(
            "İmsak" to timings.Imsak,
            "Güneş" to timings.Sunrise,
            "Öğle" to timings.Dhuhr,
            "İkindi" to timings.Asr,
            "Akşam" to timings.Maghrib,
            "Yatsı" to timings.Isha
        )

        for (prayer in prayerList) {
            try {
                val prayerTime = Calendar.getInstance()
                val parts = prayer.second.split(":")
                prayerTime.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
                prayerTime.set(Calendar.MINUTE, parts[1].toInt())
                if (prayerTime.after(now)) {
                    return "${prayer.first}'ye" to prayer.second
                }
            } catch (e: Exception) { continue }
        }
        return "İmsak'a" to timings.Imsak
    }

    fun sendPrayer(content: String) {
        viewModelScope.launch {
            try {
                val currentUser = authRepository.currentUser
                val senderName = currentUser?.name ?: "Misafir"
                val newPrayer = UserPrayer(
                    id = UUID.randomUUID().toString(),
                    userName = senderName,
                    content = content,
                    timestamp = System.currentTimeMillis()
                )
                firestore.collection("prayers").document(newPrayer.id).set(newPrayer).await()
            } catch (e: Exception) { e.printStackTrace() }
        }
    }

    private fun calculateRemainingTime(targetTime: String): String {
        try {
            val now = Calendar.getInstance()
            val target = Calendar.getInstance()
            val parts = targetTime.split(":")
            target.set(Calendar.HOUR_OF_DAY, parts[0].toInt())
            target.set(Calendar.MINUTE, parts[1].toInt())
            target.set(Calendar.SECOND, 0)

            if (target.before(now)) target.add(Calendar.DAY_OF_YEAR, 1)

            val diff = target.timeInMillis - now.timeInMillis
            val hours = diff / (1000 * 60 * 60)
            val minutes = (diff / (1000 * 60)) % 60
            val seconds = (diff / 1000) % 60
            return String.format("%02d:%02d:%02d", hours, minutes, seconds)
        } catch (e: Exception) {
            return "00:00:00"
        }
    }
}
