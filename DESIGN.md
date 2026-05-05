# WFM App - System Design Document

## 1. Overview

**Project:** Workforce Management App for UGVCL Smart Meter Installation (Iskraemeco AMISP)

**Purpose:** Mobile app for field technicians to manage smart meter Consumer Indexing (CI), Meter Installation (MI), Meter Returns, Site Surveys, and RNI reporting with offline-first capability.

**Target Users:**
- Field Technicians (CI/MI work)
- Supervisors (task assignment, monitoring)
- Warehouse Managers (inventory, GRN, challans)
- Admin/Project Managers (reports, SLA tracking)

---

## 2. Architecture

### 2.1 High-Level Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                     │
│         Jetpack Compose + Material 3 + MVVM              │
├─────────────────────────────────────────────────────────┤
│                     DOMAIN LAYER                         │
│          Use Cases + Repository Interfaces               │
├─────────────────────────────────────────────────────────┤
│                      DATA LAYER                          │
│    Room DB (Local) ←→ Sync Engine ←→ Supabase (Remote)  │
├─────────────────────────────────────────────────────────┤
│                   INFRASTRUCTURE                         │
│  WorkManager │ CameraX │ ML Kit │ Location │ Hilt DI    │
└─────────────────────────────────────────────────────────┘
```

### 2.2 Design Principles

| Principle | Implementation |
|-----------|---------------|
| Offline-First | Room DB as source of truth; sync when connected |
| Clean Architecture | Strict layer separation (data/domain/presentation) |
| Single Source of Truth | Room DB → UI observes via Flow |
| Dependency Inversion | Domain defines interfaces; Data implements them |
| Unidirectional Data Flow | Event → ViewModel → State → Compose UI |

### 2.3 Tech Stack

| Component | Technology | Reason |
|-----------|-----------|--------|
| Language | Kotlin | Official Android language |
| UI | Jetpack Compose | Modern declarative UI |
| Design System | Material 3 | UGVCL branding compatible |
| Local DB | Room | Type-safe SQLite, offline support |
| Remote DB | Supabase (PostgreSQL) | Free tier, SQL, RLS, real-time |
| Auth | Firebase Phone Auth | OTP-based, 10K free/month |
| DI | Hilt | Official Android DI |
| Background | WorkManager | Reliable sync even when app closed |
| Camera | CameraX | Consistent camera API |
| Barcode | ML Kit | On-device barcode scanning |
| Location | FusedLocationProvider | Battery-efficient GPS |
| Export | Apache POI | Excel report generation |

---

## 3. Data Model

### 3.1 Entity Relationship Diagram

```
┌──────────┐     ┌──────────┐     ┌──────────┐
│  Users   │────<│  Tasks   │>────│  Meters  │
└──────────┘     └──────────┘     └──────────┘
     │                │                 │
     │                ▼                 │
     │         ┌─────────────┐         │
     │         │ Submissions │─────────┘
     │         │ (CI/MI/MR)  │
     │         └─────────────┘
     │                │
     │                ▼
     │         ┌─────────────┐
     │         │   Photos    │
     │         └─────────────┘
     │
     ▼
┌──────────┐     ┌──────────┐     ┌──────────┐
│Warehouse │────<│  Challan  │>────│   GRN    │
└──────────┘     └──────────┘     └──────────┘
                      │
                      ▼
               ┌─────────────┐
               │    RNI      │
               └─────────────┘
```

### 3.2 Core Entities

#### User
```
- id: UUID (PK)
- name: String
- mobile: String (unique, login via OTP)
- role: Enum [TECHNICIAN, SUPERVISOR, WAREHOUSE, ADMIN]
- imei: String (device binding)
- circle: String (UGVCL hierarchy)
- division: String
- subdivision: String
- section: String
- isActive: Boolean
```

#### Task
```
- id: UUID (PK)
- taskType: Enum [CI, MI, METER_RETURN, SITE_SURVEY]
- status: Enum [ASSIGNED, IN_PROGRESS, COMPLETED, REJECTED, REASSIGNED]
- assignedTo: UUID (FK → User)
- assignedBy: UUID (FK → User)
- consumerNo: String
- consumerName: String
- address: String
- meterNo: String (nullable, assigned for MI)
- latitude: Double
- longitude: Double
- dueDate: Date
- priority: Enum [NORMAL, HIGH, URGENT]
- createdAt: Timestamp
- completedAt: Timestamp (nullable)
```

#### CI Submission
```
- id: UUID (PK)
- taskId: UUID (FK → Task)
- consumerNo: String
- consumerName: String
- address: String
- meterLocation: String
- existingMeterNo: String
- existingMeterReading: String
- ctRatio: String
- meterType: Enum [1PH, 3PH, CT_OPERATED, HT]
- sanctionedLoad: Double
- connectionType: String
- poleNo: String
- dtcCode: String
- feederName: String
- substationName: String
- gpsLat: Double
- gpsLng: Double
- photoSiteUrl: String
- photoMeterUrl: String
- photoNameplateUrl: String
- signatureUrl: String
- remarks: String
- submittedAt: Timestamp
```

#### MI Submission
```
- id: UUID (PK)
- taskId: UUID (FK → Task)
- consumerNo: String
- oldMeterNo: String
- oldMeterReading: String
- newMeterNo: String (barcode scanned)
- newMeterReading: String
- simNo: String
- modemNo: String
- sealNo: String
- installationType: Enum [INDOOR, OUTDOOR, POLE, GROUND]
- communicationStatus: Enum [ACTIVE, INACTIVE, PENDING]
- meterCondition: Enum [OK, DAMAGED, MISMATCH]
- gpsLat: Double
- gpsLng: Double
- photoOldMeterUrl: String
- photoNewMeterUrl: String
- photoInstallationUrl: String
- photoSealUrl: String
- photoSimUrl: String
- signatureUrl: String
- remarks: String
- submittedAt: Timestamp
```

#### Warehouse / GRN
```
- id: UUID (PK)
- grnNo: String (unique)
- receivedFrom: String
- receivedBy: UUID (FK → User)
- receivedDate: Date
- meterType: String
- quantity: Int
- meterSerialStart: String
- meterSerialEnd: String
- challanRef: String
- status: Enum [PENDING, ACKNOWLEDGED, VERIFIED]
```

#### RNI (Reason for Non-Installation)
```
- id: UUID (PK)
- taskId: UUID (FK → Task)
- rniCode: Enum [LOCKED, METER_INSIDE, CONSUMER_REFUSED, UNSAFE, 
                  NO_SPACE, WRONG_ADDRESS, ALREADY_INSTALLED,
                  LOAD_MISMATCH, NETWORK_ISSUE, POLE_REQUIRED,
                  CT_REQUIRED, OTHER]
- description: String
- photoUrl: String
- gpsLat: Double
- gpsLng: Double
- revisitDate: Date (nullable)
- escalated: Boolean
- submittedAt: Timestamp
```

---

## 4. Module Design

### 4.1 Authentication Module

```
┌─────────────────────────────────────┐
│         Auth Flow                    │
├─────────────────────────────────────┤
│ 1. Enter Mobile Number              │
│ 2. Firebase sends OTP               │
│ 3. Verify OTP                       │
│ 4. Check IMEI binding (server)      │
│ 5. Check Geo-fence (optional)       │
│ 6. Create session (24h expiry)      │
│ 7. Navigate to Dashboard            │
└─────────────────────────────────────┘
```

**Security Features:**
- IMEI-based device binding (1 device per user)
- Geo-fence validation (optional, per circle)
- Session timeout (configurable, default 24h)
- Force logout on suspicious activity

### 4.2 Task Management Module

```
┌────────────┐    ┌─────────────┐    ┌────────────┐
│ Task List  │───>│ Task Detail │───>│ Submission │
│ (Filtered) │    │ (Map + Info)│    │   Form     │
└────────────┘    └─────────────┘    └────────────┘
      │                                     │
      ▼                                     ▼
┌────────────┐                      ┌────────────┐
│  Filters:  │                      │  Actions:  │
│ - Status   │                      │ - Submit   │
│ - Type     │                      │ - RNI      │
│ - Date     │                      │ - Hold     │
│ - Priority │                      │ - Photos   │
└────────────┘                      └────────────┘
```

### 4.3 Offline Sync Module

```
┌─────────────────────────────────────────────┐
│              Sync Strategy                    │
├─────────────────────────────────────────────┤
│                                             │
│  LOCAL (Room)          REMOTE (Supabase)    │
│  ┌─────────┐          ┌─────────────┐      │
│  │ Submit  │──Queue──>│   Sync      │      │
│  │  Form   │          │  Worker     │      │
│  └─────────┘          └──────┬──────┘      │
│                               │             │
│  ┌─────────┐                  │             │
│  │  Sync   │<───Pull─────────┘             │
│  │ Queue   │                                │
│  └─────────┘                                │
│                                             │
│  Priority: Photos last, data first          │
│  Retry: Exponential backoff (3 attempts)    │
│  Conflict: Server wins (last-write-wins)    │
└─────────────────────────────────────────────┘
```

**Sync Rules:**
1. All submissions save to Room first (immediate)
2. SyncWorker runs every 15 minutes (or on connectivity change)
3. Photos upload via PhotoUploadWorker (chunked, resumable)
4. Conflict resolution: server timestamp wins
5. Failed syncs retry with exponential backoff

### 4.4 Camera & Media Module

```
Features:
├── Photo Capture (CameraX)
│   ├── Auto-compression (max 1MB)
│   ├── GPS EXIF tagging
│   ├── Timestamp watermark
│   └── Multiple photos per submission
├── Barcode Scanning (ML Kit)
│   ├── Meter serial number
│   ├── SIM ICCID
│   └── Modem serial
└── Signature Capture
    └── Canvas-based touch input
```

### 4.5 Reporting Module

```
Reports Available:
├── Daily Progress (CI/MI count per technician)
├── SLA Compliance (target vs actual)
├── RNI Summary (by code, by area)
├── Warehouse Stock (in/out/balance)
├── Pending Tasks (aging analysis)
└── Export Formats: Excel (.xlsx), CSV
```

---

## 5. Screen Flow

### 5.1 Navigation Map

```
Splash → Login → OTP Verify → Dashboard
                                    │
                    ┌───────────────┼───────────────┐
                    ▼               ▼               ▼
              Task List        Warehouse        Reports
                    │               │               │
              ┌─────┼─────┐    ┌───┼───┐      ┌───┼───┐
              ▼     ▼     ▼    ▼   ▼   ▼      ▼       ▼
            CI    MI    MR   GRN Chal Recon  Daily   Export
           Form  Form  Form       lan        SLA
              │     │     │
              ▼     ▼     ▼
           Photo  Scan  Submit → Sync → Done ✓
```

### 5.2 Key Screens

| Screen | Description | Key Components |
|--------|-------------|----------------|
| Dashboard | KPIs, today's tasks, quick actions | KPI cards, task counter, alerts |
| Task List | Filterable list of assigned tasks | Search, filters, status chips |
| CI Form | Consumer indexing data entry | GPS, photos, dropdowns, validation |
| MI Form | Meter installation with barcode | Barcode scanner, photos, seal no |
| RNI Report | Reason for non-installation | Code picker, photo, revisit date |
| Warehouse | GRN, Challan, Stock | Tabs, forms, reconciliation |
| SLA Dashboard | Target vs achievement | Progress bars, charts, hierarchy |
| Admin Panel | User management, bulk assign | Data tables, CSV import |

---

## 6. Security Design

### 6.1 Authentication & Authorization

```
┌─────────────────────────────────────┐
│         Security Layers              │
├─────────────────────────────────────┤
│ L1: Firebase Phone Auth (OTP)       │
│ L2: IMEI Device Binding             │
│ L3: Role-Based Access (RLS)         │
│ L4: Geo-fence Validation            │
│ L5: Session Management (24h)        │
│ L6: API Row-Level Security          │
└─────────────────────────────────────┘
```

### 6.2 Data Security

| Aspect | Implementation |
|--------|---------------|
| At Rest | Room DB (app sandbox, encrypted optional) |
| In Transit | HTTPS/TLS to Supabase |
| Photos | Supabase Storage with signed URLs |
| API Keys | BuildConfig (not in source) |
| Row Access | Supabase RLS policies per role |

### 6.3 Role Permissions

| Feature | Technician | Supervisor | Warehouse | Admin |
|---------|:----------:|:----------:|:---------:|:-----:|
| View own tasks | ✅ | ✅ | ❌ | ✅ |
| Submit CI/MI | ✅ | ❌ | ❌ | ❌ |
| Assign tasks | ❌ | ✅ | ❌ | ✅ |
| GRN/Challan | ❌ | ❌ | ✅ | ✅ |
| View reports | ❌ | ✅ | ✅ | ✅ |
| Manage users | ❌ | ❌ | ❌ | ✅ |
| Export data | ❌ | ✅ | ✅ | ✅ |

---

## 7. Offline Strategy

### 7.1 Data Availability

| Data | Offline Available | Sync Direction |
|------|:-----------------:|:--------------:|
| Tasks | ✅ | Pull (server → local) |
| Submissions | ✅ | Push (local → server) |
| Photos | ✅ (local) | Push (upload when online) |
| Master data | ✅ (cached) | Pull (periodic refresh) |
| Reports | ⚠️ (local only) | Pull (when online) |

### 7.2 Conflict Resolution

```
Strategy: Last-Write-Wins with Server Priority

1. Each record has `updatedAt` timestamp
2. On sync conflict:
   - Server version wins
   - Local changes queued for re-submission
   - User notified of conflicts
3. Photos: never conflict (append-only)
4. Tasks: server state is authoritative
```

---

## 8. Performance Targets

| Metric | Target |
|--------|--------|
| App launch (cold) | < 3 seconds |
| Form submission (local) | < 500ms |
| Photo capture to save | < 2 seconds |
| Barcode scan | < 1 second |
| Sync cycle | < 30 seconds (50 records) |
| APK size | < 25 MB |
| Battery drain | < 5%/hour active use |
| Offline storage | Up to 1000 tasks + photos |

---

## 9. Deployment Architecture

```
┌──────────────┐         ┌──────────────────┐
│  Android App │────────>│  Firebase Auth   │
│  (APK/AAB)   │         │  (OTP)           │
└──────┬───────┘         └──────────────────┘
       │
       │ HTTPS
       ▼
┌──────────────────┐     ┌──────────────────┐
│   Supabase       │────>│  PostgreSQL      │
│   (API Gateway)  │     │  (Database)      │
├──────────────────┤     └──────────────────┘
│   Storage        │
│   (Photos/Docs)  │
└──────────────────┘
```

**Hosting:**
- Supabase Free Tier: 500MB DB, 1GB Storage, 50K auth users
- Firebase Free Tier: 10K OTP/month
- Total monthly cost: **₹0** (within free tiers for pilot)

---

## 10. UGVCL Hierarchy Mapping

```
UGVCL Structure:
├── Circle (e.g., Mehsana, Palanpur)
│   ├── Division
│   │   ├── Sub-Division
│   │   │   ├── Section
│   │   │   │   ├── Feeder
│   │   │   │   │   └── DTC (Distribution Transformer)
│   │   │   │   │       └── Consumer
```

Each user is mapped to a Section. Tasks are assigned within hierarchy boundaries. Reports aggregate up the hierarchy.

---

## 11. Future Enhancements (P2/P3)

| Feature | Priority | Effort |
|---------|----------|--------|
| QC/Audit module | P2 | 2 weeks |
| Payment calculation | P2 | 1 week |
| HES commissioning integration | P2 | 2 weeks |
| Real-time dashboard (web) | P3 | 3 weeks |
| Push notifications | P3 | 1 week |
| Multi-language (Gujarati) | P3 | 1 week |
| Dark mode | P3 | 2 days |
| Biometric login | P3 | 3 days |
