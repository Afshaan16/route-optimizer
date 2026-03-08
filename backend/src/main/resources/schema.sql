-- ============================================================
-- RouteOps Supply Chain AI — PostgreSQL Schema
-- Run this on your production PostgreSQL database
-- ============================================================

-- Enable PostGIS extension for geospatial queries (optional, for advanced routing)
-- CREATE EXTENSION IF NOT EXISTS postgis;

-- ============================================================
-- TABLE: conflict_zones
-- ============================================================
CREATE TABLE IF NOT EXISTS conflict_zones (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255)    NOT NULL,
    latitude        DOUBLE PRECISION NOT NULL,
    longitude       DOUBLE PRECISION NOT NULL,
    severity        VARCHAR(20)     NOT NULL CHECK (severity IN ('low','medium','high','critical')),
    radius_km       INTEGER         NOT NULL,
    description     TEXT,
    is_active       BOOLEAN         DEFAULT TRUE,
    reported_at     TIMESTAMP       DEFAULT NOW(),
    updated_at      TIMESTAMP       DEFAULT NOW()
);

CREATE INDEX idx_conflict_zones_active ON conflict_zones(is_active);
CREATE INDEX idx_conflict_zones_severity ON conflict_zones(severity);

-- ============================================================
-- TABLE: supply_routes
-- ============================================================
CREATE TABLE IF NOT EXISTS supply_routes (
    id              BIGSERIAL PRIMARY KEY,
    name            VARCHAR(255)    NOT NULL,
    origin          VARCHAR(255)    NOT NULL,
    destination     VARCHAR(255)    NOT NULL,
    origin_lat      DOUBLE PRECISION,
    origin_lng      DOUBLE PRECISION,
    dest_lat        DOUBLE PRECISION,
    dest_lng        DOUBLE PRECISION,
    waypoints_json  TEXT,   -- JSON array: [[lat,lng], ...]
    status          VARCHAR(20)     NOT NULL CHECK (status IN ('safe','caution','blocked')),
    risk_score      INTEGER         CHECK (risk_score BETWEEN 0 AND 100),
    distance        VARCHAR(50),
    estimated_time  VARCHAR(50),
    transport_mode  VARCHAR(100),
    avoids_zones    TEXT,   -- Comma-separated conflict zone names
    is_active       BOOLEAN         DEFAULT TRUE,
    created_at      TIMESTAMP       DEFAULT NOW(),
    updated_at      TIMESTAMP       DEFAULT NOW()
);

CREATE INDEX idx_routes_status ON supply_routes(status);
CREATE INDEX idx_routes_risk ON supply_routes(risk_score);
CREATE INDEX idx_routes_active ON supply_routes(is_active);

-- ============================================================
-- TABLE: chat_sessions (optional: store chat history)
-- ============================================================
CREATE TABLE IF NOT EXISTS chat_sessions (
    id              BIGSERIAL PRIMARY KEY,
    session_id      VARCHAR(100)    NOT NULL UNIQUE,
    messages_json   TEXT,   -- Full conversation history as JSON
    created_at      TIMESTAMP       DEFAULT NOW(),
    updated_at      TIMESTAMP       DEFAULT NOW()
);

-- ============================================================
-- SEED DATA — Conflict Zones
-- ============================================================
INSERT INTO conflict_zones (name, latitude, longitude, severity, radius_km, description) VALUES
('Eastern Ukraine',     48.5,   37.5,   'critical', 150, 'Active armed conflict in Donetsk/Luhansk regions'),
('Gaza Strip',          31.5,   34.4,   'critical', 40,  'Ongoing military operations'),
('Sudan (Khartoum)',    15.5,   32.5,   'high',     100, 'Civil war between SAF and RSF forces'),
('Myanmar (Rakhine)',   20.1,   92.9,   'high',     80,  'Military conflict with resistance forces'),
('Yemen (Sanaa)',       15.3,   44.2,   'critical', 120, 'Houthi-controlled areas, maritime threats'),
('Somalia (Mogadishu)', 2.0,   45.3,   'medium',   60,  'Al-Shabaab activity, piracy risk'),
('DRC (Kivu)',          -1.6,  29.0,   'high',     90,  'M23 rebel activity in eastern DRC'),
('Mali (Bamako region)',13.5,  -5.0,   'medium',   70,  'Jihadist insurgency in Sahel region');

-- ============================================================
-- SEED DATA — Supply Routes
-- ============================================================
INSERT INTO supply_routes (name, origin, destination, origin_lat, origin_lng, dest_lat, dest_lng,
    waypoints_json, status, risk_score, distance, estimated_time, transport_mode, avoids_zones) VALUES

('Europe–Asia Northern Corridor',
 'Warsaw, Poland', 'Almaty, Kazakhstan',
 52.2297, 21.0122, 43.2220, 76.8512,
 '[[54.0,23.0],[55.0,30.0],[56.0,38.0],[54.0,53.0],[52.0,63.0],[50.0,70.0]]',
 'safe', 12, '4,200 km', '3.5 days', 'Road + Rail', 'Eastern Ukraine'),

('Middle East Bypass Route',
 'Istanbul, Turkey', 'Dubai, UAE',
 41.0082, 28.9784, 25.2048, 55.2708,
 '[[37.0,36.0],[33.5,36.5],[30.0,39.0],[26.0,45.0],[25.5,51.0]]',
 'caution', 38, '2,800 km', '2.1 days', 'Road + Sea', 'Yemen (Sanaa)'),

('African Safe Corridor',
 'Cairo, Egypt', 'Nairobi, Kenya',
 30.0444, 31.2357, -1.2921, 36.8219,
 '[[25.0,33.0],[18.0,34.0],[12.0,35.0],[5.0,36.0]]',
 'caution', 45, '3,600 km', '4.2 days', 'Road', 'Sudan (Khartoum),Somalia (Mogadishu)'),

('Southeast Asia Maritime Route',
 'Colombo, Sri Lanka', 'Singapore',
 6.9271, 79.8612, 1.3521, 103.8198,
 '[[7.0,85.0],[6.0,92.0],[4.0,98.0],[2.0,102.0]]',
 'safe', 8, '2,400 km', '1.8 days', 'Maritime', 'Myanmar (Rakhine)');
