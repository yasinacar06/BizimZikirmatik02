package com.example.bizimzikirmatik.data.repository

import com.example.bizimzikirmatik.data.model.User
import com.example.bizimzikirmatik.data.model.UserZikirProgress
import com.example.bizimzikirmatik.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val firestore: FirebaseFirestore
) : AuthRepository {

    override val currentUser: User?
        get() = auth.currentUser?.let {
            User(
                uid = it.uid,
                name = it.displayName ?: "",
                email = it.email ?: "",
                photoUrl = it.photoUrl?.toString() ?: ""
            )
        }

    override fun loginWithGoogle(idToken: String): Flow<Result<User>> = callbackFlow {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        try {
            val authResult = auth.signInWithCredential(credential).await()
            val firebaseUser = authResult.user
            if (firebaseUser != null) {
                val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
                
                val user = if (userDoc.exists()) {
                    userDoc.toObject(User::class.java)!!
                } else {
                    User(
                        uid = firebaseUser.uid,
                        name = firebaseUser.displayName ?: "",
                        email = firebaseUser.email ?: "",
                        photoUrl = firebaseUser.photoUrl?.toString() ?: "",
                        createdAt = System.currentTimeMillis()
                    )
                }
                
                val updatedUser = user.copy(
                    name = firebaseUser.displayName ?: user.name,
                    photoUrl = firebaseUser.photoUrl?.toString() ?: user.photoUrl
                )
                
                firestore.collection("users").document(updatedUser.uid).set(updatedUser, SetOptions.merge()).await()
                
                trySend(Result.success(updatedUser))
            } else {
                trySend(Result.failure(Exception("Firebase user is null")))
            }
        } catch (e: Exception) {
            trySend(Result.failure(e))
        }
        awaitClose()
    }.flowOn(Dispatchers.IO)

    override fun loginWithEmail(email: String, password: String): Flow<Result<User>> = callbackFlow {
        try {
            val authResult = auth.signInWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
            if (firebaseUser != null) {
                val userDoc = firestore.collection("users").document(firebaseUser.uid).get().await()
                val user = userDoc.toObject(User::class.java) ?: User(
                    uid = firebaseUser.uid,
                    name = firebaseUser.displayName ?: "",
                    email = firebaseUser.email ?: "",
                    photoUrl = firebaseUser.photoUrl?.toString() ?: "",
                    createdAt = System.currentTimeMillis()
                )
                trySend(Result.success(user))
            } else {
                trySend(Result.failure(Exception("Giriş başarısız.")))
            }
        } catch (e: Exception) {
            trySend(Result.failure(e))
        }
        awaitClose()
    }.flowOn(Dispatchers.IO)

    override fun registerWithEmail(email: String, password: String, name: String): Flow<Result<User>> = callbackFlow {
        try {
            val authResult = auth.createUserWithEmailAndPassword(email, password).await()
            val firebaseUser = authResult.user
            if (firebaseUser != null) {
                // Auth Profilini güncelle (DisplayName için)
                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName(name)
                    .build()
                firebaseUser.updateProfile(profileUpdates).await()

                val newUser = User(
                    uid = firebaseUser.uid,
                    name = name,
                    email = email,
                    photoUrl = "",
                    createdAt = System.currentTimeMillis()
                )
                // Firestore'a kaydet
                firestore.collection("users").document(newUser.uid).set(newUser).await()
                trySend(Result.success(newUser))
            } else {
                trySend(Result.failure(Exception("Kayıt başarısız.")))
            }
        } catch (e: Exception) {
            trySend(Result.failure(e))
        }
        awaitClose()
    }.flowOn(Dispatchers.IO)

    override fun logout() {
        auth.signOut()
    }

    override fun isUserLoggedIn(): Boolean {
        return auth.currentUser != null
    }

    override fun getAllUsers(): Flow<List<User>> = callbackFlow {
        val subscription = firestore.collection("users")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(emptyList())
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    launch(Dispatchers.Default) {
                        try {
                            val usersList = snapshot.toObjects(User::class.java)
                            trySend(usersList.sortedByDescending { it.createdAt })
                        } catch (e: Exception) {
                            trySend(emptyList())
                        }
                    }
                }
            }
        awaitClose { subscription.remove() }
    }.catch { emit(emptyList()) }.flowOn(Dispatchers.IO)

    override fun getUserById(userId: String): Flow<User?> = callbackFlow {
        val subscription = firestore.collection("users").document(userId)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    trySend(null)
                    return@addSnapshotListener
                }
                if (snapshot != null) {
                    launch(Dispatchers.Default) {
                        try {
                            trySend(snapshot.toObject(User::class.java))
                        } catch (e: Exception) {
                            trySend(null)
                        }
                    }
                }
            }
        awaitClose { subscription.remove() }
    }.catch { emit(null) }.flowOn(Dispatchers.IO)

    override suspend fun updateUserData(user: User): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            firestore.collection("users").document(user.uid).set(user, SetOptions.merge()).await()
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    override suspend fun updateZikirProgress(userId: String, progress: List<UserZikirProgress>): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val userDoc = firestore.collection("users").document(userId).get().await()
            if (userDoc.exists()) {
                firestore.collection("users").document(userId)
                    .update("zikirProgress", progress)
                    .await()
            } else {
                firestore.collection("users").document(userId)
                    .set(mapOf("zikirProgress" to progress), SetOptions.merge())
                    .await()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
