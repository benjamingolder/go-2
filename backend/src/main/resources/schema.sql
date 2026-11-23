CREATE TABLE IF NOT EXISTS go_vehicle (
    id VARCHAR(36) PRIMARY KEY,
    make VARCHAR(100) NOT NULL,
    model VARCHAR(100) NOT NULL,
    seats INTEGER NOT NULL,
    doors INTEGER NOT NULL,
    transmission VARCHAR(40) NOT NULL,
    license_plate VARCHAR(30) NOT NULL UNIQUE,
    payload_capacity DOUBLE PRECISION NOT NULL,
    cargo_volume DOUBLE PRECISION NOT NULL,
    fuel_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS go_employee (
    entra_id VARCHAR(100) PRIMARY KEY,
    role VARCHAR(20) NOT NULL
);

CREATE TABLE IF NOT EXISTS go_reservation (
    id VARCHAR(36) PRIMARY KEY,
    reservation_number VARCHAR(40) NOT NULL UNIQUE,
    start_date_time TIMESTAMP NOT NULL,
    end_date_time TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    vehicle_id VARCHAR(36) NOT NULL REFERENCES go_vehicle(id),
    employee_entra_id VARCHAR(100) NOT NULL REFERENCES go_employee(entra_id),
    CONSTRAINT reservation_period_valid CHECK (start_date_time < end_date_time)
);

CREATE INDEX IF NOT EXISTS idx_reservation_vehicle_period
    ON go_reservation(vehicle_id, start_date_time, end_date_time);
CREATE INDEX IF NOT EXISTS idx_reservation_employee
    ON go_reservation(employee_entra_id, start_date_time);
