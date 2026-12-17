USE java;
CREATE TABLE medicines (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 code VARCHAR(40) NOT NULL UNIQUE,
 name VARCHAR(150) NOT NULL,
 generic_name VARCHAR(150) NOT NULL,
 strength VARCHAR(80) NOT NULL,
 form VARCHAR(20) NOT NULL,
 active BOOLEAN NOT NULL DEFAULT TRUE,
 created_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 version BIGINT NOT NULL DEFAULT 0,
 INDEX idx_medicine_active_name(active,name)
);
CREATE TABLE prescriptions (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 reference VARCHAR(40) NOT NULL UNIQUE,
 medical_record_id BIGINT NOT NULL,
 status VARCHAR(20) NOT NULL,
 instructions VARCHAR(2000),
 issued_at DATETIME(6),
 cancelled_at DATETIME(6),
 cancellation_reason VARCHAR(500),
 created_at DATETIME(6) NOT NULL,
 updated_at DATETIME(6) NOT NULL,
 version BIGINT NOT NULL DEFAULT 0,
 FOREIGN KEY (medical_record_id) REFERENCES medical_records(id),
 CHECK (status IN ('DRAFT','ISSUED','CANCELLED')),
 INDEX idx_rx_record_status(medical_record_id,status)
);
CREATE TABLE prescription_items (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 prescription_id BIGINT NOT NULL,
 medicine_id BIGINT NOT NULL,
 medicine_name VARCHAR(150) NOT NULL,
 generic_name VARCHAR(150) NOT NULL,
 strength VARCHAR(80) NOT NULL,
 form VARCHAR(20) NOT NULL,
 dosage VARCHAR(100) NOT NULL,
 frequency VARCHAR(100) NOT NULL,
 route VARCHAR(80) NOT NULL,
 duration_days INT NOT NULL,
 instructions VARCHAR(500),
 FOREIGN KEY (prescription_id) REFERENCES prescriptions(id),
 FOREIGN KEY (medicine_id) REFERENCES medicines(id),
 CHECK (duration_days BETWEEN 1 AND 3650)
);
CREATE TABLE prescription_history (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 prescription_id BIGINT NOT NULL,
 actor_id BIGINT NOT NULL,
 action VARCHAR(20) NOT NULL,
 reason VARCHAR(500),
 previous_snapshot LONGTEXT,
 new_snapshot LONGTEXT NOT NULL,
 created_at DATETIME(6) NOT NULL,
 FOREIGN KEY (prescription_id) REFERENCES prescriptions(id),
 FOREIGN KEY (actor_id) REFERENCES users(id),
 INDEX idx_rx_history(prescription_id,created_at)
);
