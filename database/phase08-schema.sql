USE java;
CREATE TABLE appointments (
 id BIGINT AUTO_INCREMENT PRIMARY KEY,
 reference VARCHAR(40) NOT NULL UNIQUE,
 doctor_id BIGINT NOT NULL, patient_id BIGINT NOT NULL,
 appointment_date DATE NOT NULL, start_time TIME(6) NOT NULL, end_time TIME(6) NOT NULL,
 status VARCHAR(20) NOT NULL, consultation_fee DECIMAL(10,2) NOT NULL,
 reason VARCHAR(500), created_at DATETIME(6) NOT NULL, updated_at DATETIME(6) NOT NULL,
 version BIGINT NOT NULL DEFAULT 0,
 FOREIGN KEY (doctor_id) REFERENCES doctor(id), FOREIGN KEY (patient_id) REFERENCES patient(id),
 CHECK (start_time < end_time), CHECK (consultation_fee >= 0),
 CHECK (status IN ('PENDING','CONFIRMED','CHECKED_IN','IN_PROGRESS','COMPLETED','CANCELLED','NO_SHOW')),
 INDEX idx_appt_doctor_date (doctor_id,appointment_date,start_time),
 INDEX idx_appt_patient_date (patient_id,appointment_date,start_time)
);
CREATE TABLE appointment_history (
 id BIGINT AUTO_INCREMENT PRIMARY KEY, appointment_id BIGINT NOT NULL, actor_id BIGINT NOT NULL,
 action VARCHAR(20) NOT NULL, old_status VARCHAR(20), new_status VARCHAR(20) NOT NULL,
 old_date DATE, old_start TIME(6), old_end TIME(6), new_date DATE NOT NULL,
 new_start TIME(6) NOT NULL, new_end TIME(6) NOT NULL, reason VARCHAR(500), created_at DATETIME(6) NOT NULL,
 FOREIGN KEY (appointment_id) REFERENCES appointments(id), FOREIGN KEY (actor_id) REFERENCES users(id),
 INDEX idx_appt_history (appointment_id,created_at)
);
