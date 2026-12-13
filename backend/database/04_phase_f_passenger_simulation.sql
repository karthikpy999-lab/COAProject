-- RAILCORE Phase F additive migration (SIMULATED PASSENGER OPERATIONS ONLY)
-- Additive only: CREATE TABLE / INSERT seed data. No DROP/TRUNCATE/ALTER destructive operations.
-- All data is illustrative/simulated for academic demo; no real railway booking/PNR/payment/inventory.

USE railcore_coa;

CREATE TABLE IF NOT EXISTS simulated_train_service (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    train_number VARCHAR(10) NOT NULL,
    train_name VARCHAR(120) NOT NULL,
    source_station_code VARCHAR(10) NOT NULL,
    source_station_name VARCHAR(120) NOT NULL,
    destination_station_code VARCHAR(10) NOT NULL,
    destination_station_name VARCHAR(120) NOT NULL,
    departure_time TIME NOT NULL,
    arrival_time TIME NOT NULL,
    duration_minutes INT NOT NULL,
    distance_km INT NOT NULL,
    running_days VARCHAR(60) NOT NULL,
    classes_json JSON NOT NULL,
    base_fare_inr DECIMAL(10,2) NOT NULL,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_sim_train_service UNIQUE (train_number, source_station_code, destination_station_code, departure_time),
    CONSTRAINT chk_sim_train_duration CHECK (duration_minutes > 0),
    CONSTRAINT chk_sim_train_distance CHECK (distance_km > 0)
) ENGINE=InnoDB;

CREATE TABLE IF NOT EXISTS simulated_booking (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    pnr VARCHAR(20) NOT NULL,
    client_scope_key VARCHAR(80) NOT NULL,
    train_service_id BIGINT NULL,
    train_number VARCHAR(10) NOT NULL,
    train_name VARCHAR(120) NOT NULL,
    source_station VARCHAR(120) NOT NULL,
    destination_station VARCHAR(120) NOT NULL,
    journey_date DATE NOT NULL,
    travel_class VARCHAR(40) NOT NULL,
    quota VARCHAR(40) NOT NULL,
    passenger_count INT NOT NULL,
    passenger_name VARCHAR(120) NOT NULL,
    booking_status VARCHAR(30) NOT NULL,
    fare_amount_inr DECIMAL(10,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'INR',
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    notes VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uq_sim_booking_pnr UNIQUE (pnr),
    CONSTRAINT fk_sim_booking_train FOREIGN KEY (train_service_id) REFERENCES simulated_train_service(id) ON DELETE SET NULL,
    CONSTRAINT chk_sim_booking_passengers CHECK (passenger_count BETWEEN 1 AND 6),
    CONSTRAINT chk_sim_booking_status CHECK (booking_status IN ('CONFIRMED','CANCELLED','REFUNDED'))
) ENGINE=InnoDB;

CREATE INDEX idx_sim_booking_scope_created ON simulated_booking(client_scope_key, created_at);
CREATE INDEX idx_sim_booking_pnr ON simulated_booking(pnr);
CREATE INDEX idx_sim_booking_status ON simulated_booking(booking_status);

CREATE TABLE IF NOT EXISTS simulated_refund (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    booking_id BIGINT NOT NULL,
    refund_reference VARCHAR(30) NOT NULL,
    refund_status VARCHAR(30) NOT NULL,
    refund_amount_inr DECIMAL(10,2) NOT NULL,
    reason VARCHAR(255) NULL,
    simulated BOOLEAN NOT NULL DEFAULT TRUE,
    requested_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    CONSTRAINT uq_sim_refund_booking UNIQUE (booking_id),
    CONSTRAINT uq_sim_refund_reference UNIQUE (refund_reference),
    CONSTRAINT fk_sim_refund_booking FOREIGN KEY (booking_id) REFERENCES simulated_booking(id) ON DELETE CASCADE,
    CONSTRAINT chk_sim_refund_status CHECK (refund_status IN ('INITIATED','COMPLETED','REJECTED'))
) ENGINE=InnoDB;

-- Illustrative seed data (synthetic/demo only). INSERT IGNORE keeps migration additive/idempotent.
INSERT IGNORE INTO simulated_train_service
(id, train_number, train_name, source_station_code, source_station_name, destination_station_code, destination_station_name,
 departure_time, arrival_time, duration_minutes, distance_km, running_days, classes_json, base_fare_inr, simulated, active)
VALUES
(1001,'12627','Karnataka Express (Demo)','SBC','KSR Bengaluru','NDLS','New Delhi','19:20:00','05:30:00',2050,2365,'Daily','["SL","3A","2A","1A"]',1850.00,TRUE,TRUE),
(1002,'12951','Mumbai Rajdhani (Demo)','MMCT','Mumbai Central','NDLS','New Delhi','17:24:00','08:32:00',908,1384,'Daily','["3A","2A","1A"]',2200.00,TRUE,TRUE),
(1003,'12245','Howrah Duronto (Demo)','YPR','Yesvantpur Junction','HWH','Howrah Junction','11:00:00','16:00:00',1740,1946,'Mon,Thu','["SL","3A","2A","1A"]',2100.00,TRUE,TRUE),
(1004,'22691','Rajdhani Express (Demo)','SBC','KSR Bengaluru','NZM','Hazrat Nizamuddin','20:00:00','05:55:00',2035,2367,'Daily','["3A","2A","1A"]',2300.00,TRUE,TRUE),
(1005,'12007','Shatabdi Express (Demo)','MAS','MGR Chennai Central','SBC','KSR Bengaluru','06:00:00','11:00:00',300,362,'Daily','["CC","2S"]',850.00,TRUE,TRUE),
(1006,'12658','Bengaluru Mail (Demo)','MAS','MGR Chennai Central','SBC','KSR Bengaluru','22:40:00','04:20:00',340,362,'Daily','["SL","3A","2A"]',650.00,TRUE,TRUE),
(1007,'11301','Udyan Express (Demo)','SBC','KSR Bengaluru','CSMT','Mumbai CSMT','20:00:00','08:50:00',770,984,'Daily','["SL","3A","2A"]',1200.00,TRUE,TRUE),
(1008,'12158','Hutatma Express (Demo)','PUNE','Pune Junction','SBC','KSR Bengaluru','18:00:00','07:55:00',835,841,'Daily','["SL","3A","2A"]',980.00,TRUE,TRUE);
