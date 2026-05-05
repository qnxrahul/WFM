# WFM - Workforce Management App

## Project Context
Android-based Workforce Management app for UGVCL smart meter installation contractors (Iskraemeco AMISP project). Handles Consumer Indexing (CI), Meter Installation (MI), and Old Meter Return workflows.

## Tech Stack
- **Language:** Kotlin
- **UI:** Jetpack Compose + Material 3
- **Architecture:** MVVM + Clean Architecture (data/domain/presentation layers)
- **Local DB:** Room (offline-first)
- **Remote Backend:** Supabase (Auth, PostgreSQL, Storage)
- **DI:** Hilt
- **Networking:** Retrofit + OkHttp
- **Background:** WorkManager (sync, photo upload)
- **Camera:** CameraX
- **Barcode:** ML Kit Barcode Scanning
- **Location:** Google Play Services Location
- **Excel Export:** Apache POI

## Modules
1. Authentication & Role Management (Admin, Supervisor, Contractor, Team)
2. Meter Allocation & CSV Import
3. Task Assignment (hierarchy-based)
4. Consumer Indexing (CI) - optional step
5. Meter Installation (MI) - mandatory
6. Old Meter Return
7. Validation Workflow (supervisor approvals)
8. Reporting & Excel Export
9. Admin Dashboard

## DISCOM Hierarchy
Zone → Division → Sub-division → Substation → Feeder → DT

## Coding Conventions
- Use Kotlin coroutines + Flow for async
- Repository pattern for data layer
- Use cases in domain layer
- ViewModels in presentation layer
- Navigation with Compose Navigation
- State management with StateFlow
