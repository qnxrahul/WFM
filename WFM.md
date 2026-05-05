# WFM - Workforce Management App

## 1. Project Overview
Develop a Workforce Management (WFM) mobile application for contractors handling Consumer Indexing (CI) and Meter Installation (MI). The app must support:
- Mixed workforce (on-role staff, subcontractors, petty contractors)
- Hierarchical task assignment (Project → Location → Unit, customizable to DISCOM hierarchy)
- Role-based logins (Admin, Supervisor, Contractor, Team/Individual)
- End-to-end workflow with approvals, rejection loops, and reporting

## 2. Core Modules

### Authentication & Role Management
- Separate logins for Admin, Supervisor, Contractor, Team/Individual
- Role-based permissions:
  - Admin: full visibility, dashboard, reporting
  - Supervisor: validate only their team's tasks
  - Contractor: manage workforce pool
  - Team/Individual: execute assigned tasks

### Meter Allocation & Import
- CSV import of allocated meters (with serial numbers)
- Validation against inventory
- Assignment linked to project hierarchy (Project → Location → Unit)

### Task Assignment
- Admin/Contractor assigns tasks by hierarchy
- Supervisor distributes tasks to teams/individuals
- Geo-linked assignment (zones, divisions, substations, feeders)

### Consumer Indexing (CI)
- Optional step (can be skipped)
- Capture consumer details (ID, address, GPS, photo)
- Supervisor validation required
- Rejected tasks loop back to same resource

### Meter Installation (MI)
- Mandatory step
- Capture proof: photos, GPS, barcode scan, old meter details
- Supervisor validation required
- Rejected tasks loop back to same resource

### Old Meter Return
- Workforce records old meter return digitally
- Store supervisor validates
- Rejected returns loop back to same resource

### Validation Workflow
- Supervisors validate only their assigned team's tasks
- Validation team dashboard consolidates approvals
- Admin sees global validation status

### Reporting
- Daily Reports: per team/person
- Timeframe Reports: weekly, monthly, custom
- Export to Excel (.xlsx) with hierarchy columns
- Metrics: completion %, pending backlog, rejection/correction rates

### Admin Dashboard
- KPIs: total meters allocated, installed, pending, rejection rate
- Project list with progress bars
- Team performance table
- Drill-down by hierarchy (Zone → Division → Sub-division → Substation → Feeder → Unit)
- Reporting section with Excel export

## 3. Technical Architecture
- **Frontend:** Flutter/React Native (cross-platform, offline-first)
- **Backend:** Node.js/Java Spring Boot REST APIs
- **Database:** PostgreSQL/SQL Server
- **Cloud Storage:** Azure/AWS for photos and CSV files
- **Security:** JWT auth, RBAC, end-to-end encryption

## 4. Data Model
- User Table: Role, login credentials, assigned hierarchy
- Project Table: Project ID, name, hierarchy definition
- Meter Table: Serial number, allocation status, installation status
- Task Table: Assigned user, project, location, unit, status
- Validation Table: Supervisor approvals, rejection logs
- Report Table: Daily/timeframe exports, linked to hierarchy

## 5. Development Roadmap
- Phase 1: Authentication, CSV import, MI workflow, rejection loop
- Phase 2: CI module with skip option, supervisor validation
- Phase 3: Admin dashboard, hierarchy builder, reporting
- Phase 4: ERP/CRM integration, advanced analytics

## 6. Success Metrics
- 100% traceability of meters to hierarchy levels
- Reduced installation cycle time by 30%
- Zero missing/duplicate consumer records
- Daily Excel reports generated consistently
- Supervisor validation restricted to assigned teams
