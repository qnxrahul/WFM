# WFM - Workforce Management App

Android-based workforce management app for UGVCL smart meter installation (Iskraemeco AMISP project).

## Tech Stack
- **Kotlin** + Jetpack Compose + Material 3
- **Room DB** (offline-first local storage)
- **Supabase** (Auth, PostgreSQL, Storage)
- **Hilt** (DI), **WorkManager** (background sync)
- **CameraX** + **ML Kit** (barcode scanning)

## Project Structure
```
app/src/main/java/com/wfm/app/
├── di/              # Hilt dependency injection modules
├── data/
│   ├── local/       # Room DB, DAOs, entities
│   ├── remote/      # Supabase config & API
│   ├── repository/  # Repository implementations
│   └── sync/        # WorkManager sync workers
├── domain/
│   ├── model/       # Domain models (Task, User, Meter)
│   ├── repository/  # Repository interfaces
│   └── usecase/     # Business logic use cases
└── presentation/
    ├── auth/        # Login screen
    ├── dashboard/   # Main dashboard
    ├── task/        # Task list
    ├── ci/          # Consumer Indexing
    ├── mi/          # Meter Installation
    ├── validation/  # Supervisor approval
    ├── navigation/  # Nav graph & routes
    └── theme/       # Material 3 theme
```

## Setup
1. Install Android Studio (Hedgehog or newer)
2. Open this folder as project
3. Create a Supabase project at https://supabase.com
4. Update credentials in `data/remote/SupabaseConfig.kt`
5. Run on device/emulator

## Supabase Tables Needed
- `profiles` (id, name, email, phone, role, zone, division, supervisor_id)
- `tasks` (id, project_id, consumer_name, meter_serial, status, assigned_user_id, supervisor_id, zone, division, feeder, ...)
- `meters` (id, serial_number, make, type, allocated, installed, project_id)
- `validations` (id, task_id, supervisor_id, status, reason, created_at)

## Build
```bash
./gradlew assembleDebug
```
