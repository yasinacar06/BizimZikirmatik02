# Project Plan

Bizim Zikirmatik: A dhikr (zikir) and hatim (Quran completion) tracking app with a social/invitation system. Users can invite others via Gmail. The app shows a list of people on the main screen. Clicking a person reveals their dhikrs and hatims. Permissions: Invited users can view others' progress but cannot edit it. Users can only edit their own data. The app integrates with Google/Gmail accounts for identity. Full Edge-to-Edge and Material 3 design.

## Project Brief

# Project Brief: Bizim Zikirmatik

Bizim Zikirmatik is a spiritual tracking application designed to help users manage their dhikr (zikir) and hatim (Quran completion) progress while fostering a supportive community through a secure social invitation system.

### Features
*   **Google Identity Integration:** Seamless and secure authentication using Google/Gmail accounts to establish user identity.
*   **Dhikr & Hatim Tracking:** Personal counters and progress bars for tracking dhikr counts and Quran completion stages.
*   **Gmail Invitation System:** A social feature allowing users to invite others via Gmail to join their spiritual circle.
*   **Community Progress Dashboard:** A main screen listing invited participants, where users can view the real-time progress of others' dhikrs and hatims.
*   **Permission-Based Visibility:** A robust permission system ensuring users can only edit their own data while invited peers are restricted to a read-only view.

### High-Level Tech Stack
*   **Language:** Kotlin
*   **UI Framework:** Jetpack Compose (Material Design 3)
*   **Concurrency:** Kotlin Coroutines & Flow
*   **Persistence:** Room Database (using **KSP** for code generation)
*   **Networking:** Retrofit & OkHttp (for social synchronization)
*   **Identity:** Google Sign-In API
*   **Image Loading:** Coil (for user profile avatars)

## Implementation Steps

### Task_1_Setup_Auth_Storage: Configure the project with Google Sign-In and Room Database. Implement the initial authentication flow to establish user identity.
- **Status:** IN_PROGRESS
- **Acceptance Criteria:**
  - Project builds successfully
  - Google Sign-In is integrated and retrieves user profile
  - Room database is set up with KSP for local storage
  - User session is persisted
- **StartTime:** 2026-03-23 09:06:27 TRT

### Task_2_Personal_Tracker: Develop the core Dhikr and Hatim tracking features, including UI for counters and progress bars, and Room integration for local data persistence.
- **Status:** PENDING
- **Acceptance Criteria:**
  - User can add and update personal Dhikrs and Hatims
  - Counters and progress bars update in real-time
  - Data is correctly saved to and loaded from Room
  - Material 3 design guidelines are followed

### Task_3_Invitation_and_Sync: Implement the social invitation system via Gmail and integrate Retrofit for synchronizing progress data with a remote service.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Invitation system allows inviting users via Gmail
  - Retrofit services are implemented for data synchronization
  - User permissions are enforced: users can only edit their own data
  - Progress data is synced between local and remote storage

### Task_4_Community_Dashboard_UX: Create the Community Progress Dashboard and refine the UI with vibrant Material 3 themes, Edge-to-Edge display, and an adaptive icon.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Main screen displays a list of invited participants
  - Clicking a participant shows their progress in a read-only view
  - App uses a vibrant Material 3 color scheme and full Edge-to-Edge display
  - Adaptive app icon is implemented

### Task_5_Final_Verification: Perform final testing and verification of the entire application to ensure stability, performance, and alignment with requirements.
- **Status:** PENDING
- **Acceptance Criteria:**
  - Application builds and runs without crashes
  - All functional requirements (Auth, Tracking, Social) are met
  - Existing tests pass
  - User interface is verified for Material 3 alignment and responsiveness

