-- Shift Roster Management System Database Schema
-- PostgreSQL Database

-- Users table for authentication (must be created first due to foreign keys)
CREATE TABLE IF NOT EXISTS users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    role VARCHAR(50) DEFAULT 'user' CHECK(role IN ('user', 'admin')),
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    last_login TIMESTAMP
);

-- Teams table
CREATE TABLE IF NOT EXISTS teams (
    team_id SERIAL PRIMARY KEY,
    team_name VARCHAR(255) NOT NULL UNIQUE,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Members table
CREATE TABLE IF NOT EXISTS members (
    member_id SERIAL PRIMARY KEY,
    team_id INTEGER NOT NULL,
    member_name VARCHAR(255) NOT NULL,
    email VARCHAR(255),
    phone VARCHAR(50),
    user_id INTEGER NOT NULL,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (team_id) REFERENCES teams(team_id) ON DELETE CASCADE,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Shift types table
CREATE TABLE IF NOT EXISTS shift_types (
    shift_id SERIAL PRIMARY KEY,
    shift_code VARCHAR(50) NOT NULL UNIQUE,
    shift_name VARCHAR(255) NOT NULL,
    shift_color VARCHAR(50) NOT NULL,
    start_time VARCHAR(10),
    end_time VARCHAR(10),
    description TEXT
);

-- Rosters table (shift assignments)
CREATE TABLE IF NOT EXISTS rosters (
    roster_id SERIAL PRIMARY KEY,
    member_id INTEGER NOT NULL,
    shift_date DATE NOT NULL,
    shift_id INTEGER NOT NULL,
    is_manual BOOLEAN DEFAULT false,
    notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE,
    FOREIGN KEY (shift_id) REFERENCES shift_types(shift_id),
    UNIQUE(member_id, shift_date)
);

-- Leaves table
CREATE TABLE IF NOT EXISTS leaves (
    leave_id SERIAL PRIMARY KEY,
    member_id INTEGER NOT NULL,
    leave_type VARCHAR(100) NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    status VARCHAR(50) DEFAULT 'Pending',
    reason TEXT,
    requested_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    approved_by VARCHAR(255),
    approved_at TIMESTAMP,
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE
);

-- Availability table
CREATE TABLE IF NOT EXISTS availability (
    availability_id SERIAL PRIMARY KEY,
    member_id INTEGER NOT NULL,
    date DATE NOT NULL,
    is_available BOOLEAN DEFAULT true,
    preferred_shift_id INTEGER,
    notes TEXT,
    FOREIGN KEY (member_id) REFERENCES members(member_id) ON DELETE CASCADE,
    FOREIGN KEY (preferred_shift_id) REFERENCES shift_types(shift_id),
    UNIQUE(member_id, date)
);

-- Sessions table for login tracking
CREATE TABLE IF NOT EXISTS sessions (
    session_id VARCHAR(255) PRIMARY KEY,
    user_id INTEGER NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    expires_at TIMESTAMP NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Insert default shift types
INSERT INTO shift_types (shift_code, shift_name, shift_color, start_time, end_time, description) VALUES ('L', 'Leave', '#FFF3CD', NULL, NULL, 'Leave or day off') ON CONFLICT (shift_code) DO NOTHING;
INSERT INTO shift_types (shift_code, shift_name, shift_color, start_time, end_time, description) VALUES ('WE', 'Weekend', '#E8F5E9', NULL, NULL, 'Weekend shift') ON CONFLICT (shift_code) DO NOTHING;
INSERT INTO shift_types (shift_code, shift_name, shift_color, start_time, end_time, description) VALUES ('WKS', 'Weekend Shift', '#F1F8E9', NULL, NULL, 'Weekend shift') ON CONFLICT (shift_code) DO NOTHING;
INSERT INTO shift_types (shift_code, shift_name, shift_color, start_time, end_time, description) VALUES ('MS', 'Morning Shift', '#E3F2FD', '07:30', '16:40', 'Morning shift') ON CONFLICT (shift_code) DO NOTHING;
INSERT INTO shift_types (shift_code, shift_name, shift_color, start_time, end_time, description) VALUES ('GS', 'General Shift', '#FFF9E6', '10:30', '19:30', 'General shift') ON CONFLICT (shift_code) DO NOTHING;
INSERT INTO shift_types (shift_code, shift_name, shift_color, start_time, end_time, description) VALUES ('ES', 'Evening Shift', '#FCE4EC', '13:00', '22:30', 'Evening shift') ON CONFLICT (shift_code) DO NOTHING;

-- Create default admin user (password: admin)
-- Password hash is SHA-256 of "admin"
INSERT INTO users (username, password_hash, full_name, role) VALUES ('admin', '8c6976e5b5410415bde908bd4dee15dfb167a9c873fc4bb8a81f6f2ab448a918', 'System Administrator', 'admin') ON CONFLICT (username) DO NOTHING;

-- Create default regular user (password: user123)
-- Password hash is SHA-256 of "user123"
INSERT INTO users (username, password_hash, full_name, role) VALUES ('user', 'e606e38b0d8c19b24cf0ee3808183162ea7cd63ff7912dbb22b5e803286b4446', 'Regular User', 'user') ON CONFLICT (username) DO NOTHING;

-- Create indexes for better performance
CREATE INDEX IF NOT EXISTS idx_members_team ON members(team_id);
CREATE INDEX IF NOT EXISTS idx_rosters_member ON rosters(member_id);
CREATE INDEX IF NOT EXISTS idx_rosters_date ON rosters(shift_date);
CREATE INDEX IF NOT EXISTS idx_leaves_member ON leaves(member_id);
CREATE INDEX IF NOT EXISTS idx_leaves_dates ON leaves(start_date, end_date);
CREATE INDEX IF NOT EXISTS idx_availability_member ON availability(member_id);
CREATE INDEX IF NOT EXISTS idx_availability_date ON availability(date);
CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_sessions_user ON sessions(user_id);

-- Made with Bob
