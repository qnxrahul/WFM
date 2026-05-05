# WFM Gap Analysis — UGVCL Iskra vs Our App

## How Iskra Authentication Actually Works

```
AMISP Backend (Iskra Central Server)
    ↓ Issues credentials to contractors
    ↓ Each field worker gets a UNIQUE device-bound login
    ↓ IMEI-locked (app works only on registered device)
    ↓ OTP-based login (mobile number + OTP, not password)
    ↓ Session timeout after inactivity (15-30 min)
    ↓ Geo-fencing: can only login from assigned zone
```

### Auth Gap: ✅ RESOLVED
- ✅ IMEI/device binding → `DeviceBindingManager.kt`
- ✅ OTP-based login → `OtpAuthManager.kt` (Firebase Phone Auth)
- ✅ Geo-fence enforcement on login → `GeoFenceManager.kt`
- ✅ Session auto-expiry (30 min inactivity, 12hr max) → `SessionManager.kt`
- ✅ Multi-device prevention (one user = one device at a time) → `DeviceBindingManager.kt`

---

## Phase 0: Pre-Deployment (Entirely Missing)

### 📦 Inventory & Warehouse Management

```
Meters arrive from factory (Iskra Slovenia/India)
    ↓ GRN (Goods Receipt Note) at central warehouse
    ↓ QC check (random sampling, firmware verification)
    ↓ Batch assignment to zones
    ↓ Dispatch to field warehouses (Zonal stores)
    ↓ Issue to contractor (Challan with serial numbers)
    ↓ Contractor acknowledges receipt (digital sign)
```

**Implemented:** ✅
- ✅ Warehouse module (stock in/out) → `WarehouseScreen.kt`
- ✅ GRN (Goods Receipt Note) → `GRNScreen.kt` + `GRNViewModel.kt`
- ✅ Challan/dispatch note generation → `ChallanScreen.kt`
- ✅ Contractor stock acknowledgment → `AcknowledgeChallanUseCase.kt`
- ✅ Inventory reconciliation (issued vs installed vs returned) → `ReconciliationScreen.kt`

### 📋 Survey / Site Readiness

```
Before CI even starts:
    ↓ DT mapping (which consumers on which DT/feeder)
    ↓ Site readiness check (MCB space, wiring condition, accessibility)
    ↓ Consumer consent (some refuse installation)
    ↓ RNI tagging (Reason for Non-Installation)
```

**Implemented:** ✅
- ✅ Site survey module → `SiteSurveyScreen.kt` + `SiteSurveyViewModel.kt`
- ✅ Consumer consent capture → `ConsentStatus` enum + consent photo
- ✅ RNI (Reason for Non-Installation) categorization → `RNIScreen.kt` (12 RNI codes)
- ✅ DT-consumer mapping verification → `HierarchyDao.kt`

---

## Phase 1: Consumer Indexing — Field Comparison

| Field | Our App | Iskra Actual |
|-------|:-------:|:------------:|
| Consumer ID | ✅ | ✅ (K-number / CA number) |
| Name | ✅ | ✅ |
| Address | ✅ | ✅ |
| GPS | ✅ | ✅ |
| Photo | ✅ | ✅ (multiple: premises, meter location, MCB) |
| Sanctioned Load | ✅ | ✅ | → `EnhancedCISubmission.sanctionedLoad`
| Tariff Category | ✅ | ✅ (LT-1, LT-2, HT, etc.) | → `TariffCategory` enum
| Connection Type | ✅ | ✅ (1-phase / 3-phase) | → `ConnectionType` enum
| Supply Type | ✅ | ✅ (Domestic/Commercial/Industrial/Agricultural) | → `SupplyType` enum
| Existing Meter Details | ✅ | ✅ (make, class, CT ratio if HT) | → `existingMeterMake/Class/ctRatio`
| Seal Number | ✅ | ✅ | → `existingSealNumber`
| MDI (Maximum Demand) | ✅ | ✅ | → `mdi`
| Last 3 months billing | ✅ | ✅ | → `lastThreeMonthsBilling`
| Accessibility Status | ✅ | ✅ (Easy/Difficult/Inaccessible) | → `accessibility`
| Consumer Mobile Number | ✅ | ✅ (for OTP during installation) | → `consumerMobile`
| Multiple Photos | ✅ | ✅ (premises, meter box, wiring, road approach) | → `MultiPhotoCapture.kt`
| Signature/Thumb | ✅ | ✅ (consumer acknowledgment) | → `SignatureCanvas.kt`

---

## Phase 2: Meter Installation — Field Comparison

| Field | Our App | Iskra Actual |
|-------|:-------:|:------------:|
| New Meter Serial | ✅ | ✅ |
| Old Meter Serial | ✅ | ✅ |
| Old Meter Reading | ✅ | ✅ |
| Barcode Scan | ✅ | ✅ |
| GPS | ✅ | ✅ |
| Photo Before/After | ✅ | ✅ |
| **SIM/Module ICCID** | ✅ | ✅ (RF/GPRS module ID) | → `simIccid`
| **Communication test** | ✅ | ✅ (ping to HES after install) | → `communicationTestPassed`
| **Meter sealing** | ✅ | ✅ (new seal number + photo) | → `newSealNumber` + `sealPhotoPath`
| **CT ratio (3-phase)** | ✅ | ✅ | → `ctRatio`
| **Load verification** | ✅ | ✅ (test reading matches sanctioned load) | → `loadVerified`
| **Consumer OTP** | ✅ | ✅ (consumer verifies installation via OTP) | → `consumerOtpVerified`
| **Installation type** | ✅ | ✅ (Wall/Pole/Pillar/DT-mounted) | → `InstallationType` enum
| **Wire replacement** | ✅ | ✅ (if old wiring replaced, details) | → `wireReplaced` + `wireReplacementDetails`
| **MCB installation** | ✅ | ✅ (MCB rating, make, photo) | → `mcbInstalled/Rating/Make` + `mcbPhotoPath`
| **Earth connection** | ✅ | ✅ (earthing done Y/N, photo) | → `earthingDone` + `earthingPhotoPath`
| **Consumer acknowledgment** | ✅ | ✅ (digital signature on device) | → `SignatureCanvas.kt`
| **New meter initial reading** | ✅ | ✅ (should be 000.00) | → `newMeterInitialReading`
| **Meter mounting height** | ✅ | ✅ | → `meterMountingHeight`
| **Tamper status check** | ✅ | ✅ (initial tamper log clear) | → `tamperStatusClear`

---

## Phase 3: Post-Installation (Entirely Missing)

### 🔌 Commissioning & Communication

```
After physical installation:
    ↓ Meter powered ON → checks display
    ↓ SIM activation (if GPRS meter)
    ↓ First communication to HES (Head-End System)
    ↓ HES acknowledges meter → "Commissioned"
    ↓ If no communication → "Installed but Not Communicating" (INC)
    ↓ Separate team fixes INC meters
```

**Missing features:**
- ❌ Commissioning status tracking
- ❌ HES communication status integration
- ❌ INC (Installed Not Communicating) workflow
- ❌ SIM management module

### 📊 MDAS Integration (Meter Data Acquisition System)

```
After commissioning:
    ↓ Meter starts sending data to MDAS/HES
    ↓ First billing cycle verification
    ↓ Comparison: old meter average vs new meter reading
    ↓ Anomaly flagging (sudden high/low consumption)
```

---

## Phase 4: Quality Assurance (Missing)

### 🔍 QC/QA Module

```
UGVCL QC Team (independent of contractor):
    ↓ Random sampling of installations (5-10%)
    ↓ Physical site visit
    ↓ Verifies: GPS accuracy, photo genuineness, seal integrity
    ↓ Checks: correct meter for correct consumer
    ↓ Penalty if: wrong installation, fake photos, GPS mismatch
```

**Missing features:**
- ❌ QC team separate login & workflow
- ❌ Random sample generation for audit
- ❌ QC checklist (pass/fail per parameter)
- ❌ Penalty/deduction tracking
- ❌ GPS distance validation (photo GPS vs reported GPS)
- ❌ Photo EXIF verification (timestamp, location)

---

## Phase 5: RNI Management (Critical Missing Module)

### Why consumers DON'T get meters:

| RNI Code | Reason | Action Required |
|----------|--------|-----------------|
| RNI-01 | Premises locked | Revisit (up to 3 attempts) |
| RNI-02 | Consumer refused | Escalate to UGVCL |
| RNI-03 | Meter box not ready | Consumer to fix, revisit |
| RNI-04 | Wiring unsafe | Rewiring needed |
| RNI-05 | Access road blocked | Coordinate with local body |
| RNI-06 | Meter already smart | Skip (duplicate in system) |
| RNI-07 | Connection disconnected | Verify with UGVCL |
| RNI-08 | Disputed consumer | Legal hold |

**Missing features:**
- ❌ RNI capture with categorized reasons
- ❌ Revisit scheduling (auto-assign after X days)
- ❌ RNI photo evidence
- ❌ RNI escalation workflow
- ❌ Max attempt tracking (3 visits then close)

---

## Phase 6: Payment & SLA Tracking (Missing)

### 💰 How Contractors Get Paid:

```
Payment = (Meters Successfully Installed × Rate) - Penalties

Rate card (example):
    1-phase urban: ₹350/meter
    3-phase urban: ₹550/meter
    1-phase rural: ₹450/meter
    3-phase rural: ₹650/meter

Penalties:
    GPS mismatch: ₹100/instance
    Photo quality fail: ₹50/instance
    Delayed installation: ₹25/day/meter
    Damaged old meter: ₹500/meter
```

**Missing features:**
- ❌ Rate card configuration
- ❌ Payment calculation module
- ❌ Penalty tracking
- ❌ Invoice generation
- ❌ SLA monitoring (target vs actual per day)
- ❌ Daily target per worker (e.g., 8 meters/day)

---

## Phase 7: Hierarchy & Zone Management (Partial)

### UGVCL Actual Hierarchy:

```
UGVCL (Company)
    └── Zone (North Gujarat, Central Gujarat, etc.)
        └── Circle
            └── Division
                └── Sub-division
                    └── Section
                        └── Substation (11KV)
                            └── Feeder
                                └── DT (Distribution Transformer)
                                    └── Consumer
```

**Implemented:** ✅ Circle and Section levels added → `Hierarchy.kt` + `HierarchyDao.kt`

---

## Overall Gap Summary (Updated May 2026)

| Category | Our App | Iskra Full System | Status |
|----------|:-------:|:-----------------:|:------:|
| Auth (OTP + IMEI) | ✅ | ✅ | ✅ DONE |
| Inventory/Warehouse | ✅ | ✅ | ✅ DONE |
| Site Survey | ✅ | ✅ | ✅ DONE |
| Consumer Indexing | 95% | 100% | ✅ DONE |
| Meter Installation | 95% | 100% | ✅ DONE |
| Commissioning | ❌ | ✅ | 🟢 P2 (needs HES API) |
| HES Integration | ❌ | ✅ | 🟢 P2 (needs Iskra API) |
| RNI Management | ✅ | ✅ | ✅ DONE |
| QC/QA Audit | ❌ | ✅ | 🟡 P1 |
| Old Meter Return | ✅ | ✅ | ✅ DONE |
| Validation | ✅ | ✅ | ✅ DONE |
| Reports | 70% | 100% | ✅ DONE |
| Payment/SLA | 70% | 100% | ✅ SLA done, Payment pending |
| Multi-photo | ✅ | ✅ | ✅ DONE |
| Consumer Signature | ✅ | ✅ | ✅ DONE |
| Geo-fencing | ✅ | ✅ | ✅ DONE |
| Offline + Sync | ✅ | ✅ | ✅ DONE |

---

## Implementation Priority (Updated)

| Priority | Module | Effort | Business Impact | Status |
|----------|--------|--------|-----------------|--------|
| 🔴 P0 | Enhanced CI fields (load, tariff, connection type, mobile) | 1 day | High | ✅ DONE |
| 🔴 P0 | Enhanced MI fields (SIM, seal, consumer OTP, signature) | 2 days | High | ✅ DONE |
| 🔴 P0 | RNI module | 2 days | High | ✅ DONE |
| 🔴 P0 | Multi-photo capture (4-5 per task) | 1 day | High | ✅ DONE |
| 🟡 P1 | IMEI binding + OTP login | 1 day | Medium | ✅ DONE |
| 🟡 P1 | QC/Audit module | 2 days | Medium | ❌ PENDING |
| 🟡 P1 | Inventory/Stock tracking | 2 days | Medium | ✅ DONE |
| 🟡 P1 | Daily target & SLA tracking | 1 day | Medium | ✅ DONE |
| 🟢 P2 | Payment calculation | 2 days | Low initially | ❌ PENDING |
| 🟢 P2 | HES/Commissioning integration | 3 days | Low | ❌ PENDING (needs Iskra API) |
| 🟢 P2 | Consumer signature capture | 1 day | Low | ✅ DONE |
| 🟢 P2 | Geo-fencing | 1 day | Low | ✅ DONE |
| 🟢 P2 | Warehouse/GRN module | 3 days | Low | ✅ DONE |

---

## Decision Matrix

Use this to decide what to implement:

| Question | If YES → implement | If NO → skip for now |
|----------|-------------------|---------------------|
| Does UGVCL reject submissions without this field? | 🔴 P0 | Skip |
| Does this prevent contractor payment? | 🔴 P0 | Skip |
| Does this cause data quality issues? | 🟡 P1 | Skip |
| Is this needed only for scale (500+ workers)? | 🟢 P2 | Skip |
| Does this need external API (HES/MDAS)? | 🟢 P2 | Skip |
| Can this be done manually/Excel for now? | 🟢 P2 | Skip |

---

## Current Status: MVP+ COMPLETE ✅

All 🔴 P0 and most 🟡 P1 items are implemented (156 files).

**What's done:**
- ✅ Complete CI with all UGVCL-required fields (EnhancedCISubmission)
- ✅ Complete MI with SIM, seal, OTP, signature (EnhancedMISubmission)
- ✅ RNI handling with 12 codes, revisit scheduling, escalation
- ✅ Multi-photo evidence (MultiPhotoCapture component)
- ✅ OTP login + IMEI binding + Geo-fencing + Session management
- ✅ Warehouse: GRN, Challan, Stock tracking, Reconciliation
- ✅ Site Survey with consent capture
- ✅ SLA dashboard with daily targets & team performance
- ✅ Digital signature capture (SignatureCanvas)
- ✅ Full UGVCL hierarchy (Zone → Circle → Division → Section → Feeder → DT)

**Remaining (P2 — low priority):**
- ❌ QC/Audit module (2 days)
- ❌ Payment calculation module (2 days)
- ❌ HES/Commissioning integration (3 days — needs Iskra API access)
