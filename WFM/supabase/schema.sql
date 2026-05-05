-- WFM Supabase Schema for UGVCL Smart Meter Installation (Iskraemeco AMISP)

-- Profiles table (extends auth.users)
CREATE TABLE profiles (
    id UUID PRIMARY KEY REFERENCES auth.users(id) ON DELETE CASCADE,
    name TEXT NOT NULL,
    email TEXT NOT NULL UNIQUE,
    phone TEXT NOT NULL,
    role TEXT NOT NULL CHECK (role IN ('ADMIN', 'SUPERVISOR', 'CONTRACTOR', 'TEAM', 'INDIVIDUAL')),
    assigned_zone TEXT,
    assigned_division TEXT,
    supervisor_id UUID REFERENCES profiles(id),
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Projects table
CREATE TABLE projects (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL,
    description TEXT,
    zone TEXT NOT NULL,
    division TEXT NOT NULL,
    subdivision TEXT NOT NULL,
    total_meters INTEGER DEFAULT 0,
    installed_meters INTEGER DEFAULT 0,
    pending_meters INTEGER DEFAULT 0,
    rejected_count INTEGER DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- Meters table
CREATE TABLE meters (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    serial_number TEXT NOT NULL UNIQUE,
    make TEXT NOT NULL,
    type TEXT NOT NULL,
    allocated BOOLEAN DEFAULT FALSE,
    installed BOOLEAN DEFAULT FALSE,
    project_id UUID REFERENCES projects(id),
    assigned_task_id UUID,
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- Tasks table
CREATE TABLE tasks (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    project_id UUID REFERENCES projects(id),
    consumer_name TEXT NOT NULL,
    consumer_address TEXT NOT NULL,
    meter_serial TEXT NOT NULL,
    old_meter_serial TEXT,
    status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'IN_PROGRESS', 'CI_COMPLETED', 'MI_COMPLETED', 'SUBMITTED', 'APPROVED', 'REJECTED')),
    assigned_user_id UUID REFERENCES profiles(id),
    supervisor_id UUID REFERENCES profiles(id),
    zone TEXT NOT NULL,
    division TEXT NOT NULL,
    subdivision TEXT NOT NULL,
    substation TEXT NOT NULL,
    feeder TEXT NOT NULL,
    dt_name TEXT NOT NULL,
    requires_ci BOOLEAN DEFAULT TRUE,
    ci_completed BOOLEAN DEFAULT FALSE,
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    rejection_reason TEXT,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- CI Submissions
CREATE TABLE ci_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id UUID REFERENCES tasks(id) NOT NULL,
    consumer_id TEXT NOT NULL,
    consumer_name TEXT NOT NULL,
    address TEXT NOT NULL,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    photo_url TEXT,
    submitted_by UUID REFERENCES profiles(id) NOT NULL,
    submitted_at TIMESTAMPTZ DEFAULT NOW()
);

-- MI Submissions
CREATE TABLE mi_submissions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id UUID REFERENCES tasks(id) NOT NULL,
    new_meter_serial TEXT NOT NULL,
    old_meter_serial TEXT,
    old_meter_reading TEXT,
    latitude DOUBLE PRECISION NOT NULL,
    longitude DOUBLE PRECISION NOT NULL,
    photo_before_url TEXT,
    photo_after_url TEXT,
    barcode_scan_result TEXT,
    submitted_by UUID REFERENCES profiles(id) NOT NULL,
    submitted_at TIMESTAMPTZ DEFAULT NOW()
);

-- Meter Returns
CREATE TABLE meter_returns (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id UUID REFERENCES tasks(id) NOT NULL,
    old_meter_serial TEXT NOT NULL,
    old_meter_reading TEXT NOT NULL,
    condition TEXT NOT NULL CHECK (condition IN ('Good', 'Damaged', 'Tampered')),
    photo_url TEXT,
    returned_to TEXT NOT NULL,
    returned_at TIMESTAMPTZ DEFAULT NOW(),
    submitted_by UUID REFERENCES profiles(id) NOT NULL
);

-- Validations
CREATE TABLE validations (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    task_id UUID REFERENCES tasks(id) NOT NULL,
    supervisor_id UUID REFERENCES profiles(id) NOT NULL,
    type TEXT NOT NULL CHECK (type IN ('CI', 'MI', 'METER_RETURN')),
    status TEXT NOT NULL DEFAULT 'PENDING' CHECK (status IN ('PENDING', 'APPROVED', 'REJECTED')),
    rejection_reason TEXT,
    submitted_at TIMESTAMPTZ DEFAULT NOW(),
    validated_at TIMESTAMPTZ
);

-- Indexes
CREATE INDEX idx_tasks_assigned_user ON tasks(assigned_user_id);
CREATE INDEX idx_tasks_supervisor ON tasks(supervisor_id);
CREATE INDEX idx_tasks_status ON tasks(status);
CREATE INDEX idx_tasks_zone_division ON tasks(zone, division);
CREATE INDEX idx_meters_project ON meters(project_id);
CREATE INDEX idx_meters_serial ON meters(serial_number);
CREATE INDEX idx_validations_supervisor ON validations(supervisor_id, status);
CREATE INDEX idx_ci_task ON ci_submissions(task_id);
CREATE INDEX idx_mi_task ON mi_submissions(task_id);

-- Row Level Security Policies

ALTER TABLE profiles ENABLE ROW LEVEL SECURITY;
ALTER TABLE tasks ENABLE ROW LEVEL SECURITY;
ALTER TABLE ci_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE mi_submissions ENABLE ROW LEVEL SECURITY;
ALTER TABLE meter_returns ENABLE ROW LEVEL SECURITY;
ALTER TABLE validations ENABLE ROW LEVEL SECURITY;
ALTER TABLE meters ENABLE ROW LEVEL SECURITY;
ALTER TABLE projects ENABLE ROW LEVEL SECURITY;

-- Profiles: users can read their own profile, admins can read all
CREATE POLICY "Users can view own profile" ON profiles FOR SELECT USING (auth.uid() = id);
CREATE POLICY "Admins can view all profiles" ON profiles FOR SELECT USING (
    EXISTS (SELECT 1 FROM profiles WHERE id = auth.uid() AND role = 'ADMIN')
);
CREATE POLICY "Supervisors can view team profiles" ON profiles FOR SELECT USING (
    EXISTS (SELECT 1 FROM profiles WHERE id = auth.uid() AND role IN ('SUPERVISOR', 'CONTRACTOR'))
    AND supervisor_id = auth.uid()
);

-- Tasks: users see their assigned tasks, supervisors see their team's tasks
CREATE POLICY "Users can view assigned tasks" ON tasks FOR SELECT USING (assigned_user_id = auth.uid());
CREATE POLICY "Supervisors can view team tasks" ON tasks FOR SELECT USING (supervisor_id = auth.uid());
CREATE POLICY "Admins can view all tasks" ON tasks FOR ALL USING (
    EXISTS (SELECT 1 FROM profiles WHERE id = auth.uid() AND role = 'ADMIN')
);
CREATE POLICY "Users can update their tasks" ON tasks FOR UPDATE USING (assigned_user_id = auth.uid());

-- Submissions: users can insert their own, supervisors can read team's
CREATE POLICY "Users can insert CI" ON ci_submissions FOR INSERT WITH CHECK (submitted_by = auth.uid());
CREATE POLICY "Users can view own CI" ON ci_submissions FOR SELECT USING (submitted_by = auth.uid());
CREATE POLICY "Supervisors can view team CI" ON ci_submissions FOR SELECT USING (
    EXISTS (SELECT 1 FROM tasks WHERE tasks.id = ci_submissions.task_id AND tasks.supervisor_id = auth.uid())
);

CREATE POLICY "Users can insert MI" ON mi_submissions FOR INSERT WITH CHECK (submitted_by = auth.uid());
CREATE POLICY "Users can view own MI" ON mi_submissions FOR SELECT USING (submitted_by = auth.uid());
CREATE POLICY "Supervisors can view team MI" ON mi_submissions FOR SELECT USING (
    EXISTS (SELECT 1 FROM tasks WHERE tasks.id = mi_submissions.task_id AND tasks.supervisor_id = auth.uid())
);

CREATE POLICY "Users can insert meter returns" ON meter_returns FOR INSERT WITH CHECK (submitted_by = auth.uid());
CREATE POLICY "Supervisors can view team meter returns" ON meter_returns FOR SELECT USING (
    EXISTS (SELECT 1 FROM tasks WHERE tasks.id = meter_returns.task_id AND tasks.supervisor_id = auth.uid())
);

-- Validations: supervisors manage their validations
CREATE POLICY "Supervisors can manage validations" ON validations FOR ALL USING (supervisor_id = auth.uid());
CREATE POLICY "Admins can manage all validations" ON validations FOR ALL USING (
    EXISTS (SELECT 1 FROM profiles WHERE id = auth.uid() AND role = 'ADMIN')
);

-- Meters & Projects: admin and contractor full access
CREATE POLICY "Admin full access meters" ON meters FOR ALL USING (
    EXISTS (SELECT 1 FROM profiles WHERE id = auth.uid() AND role IN ('ADMIN', 'CONTRACTOR'))
);
CREATE POLICY "Users can read meters" ON meters FOR SELECT USING (true);

CREATE POLICY "Admin full access projects" ON projects FOR ALL USING (
    EXISTS (SELECT 1 FROM profiles WHERE id = auth.uid() AND role = 'ADMIN')
);
CREATE POLICY "Users can read projects" ON projects FOR SELECT USING (true);

-- Storage bucket for photos
-- Run in Supabase dashboard: Create bucket "photos" with public access for authenticated users
