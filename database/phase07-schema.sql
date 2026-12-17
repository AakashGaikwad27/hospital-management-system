CREATE TABLE doctor_schedules (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    day_of_week VARCHAR(10) NOT NULL,
    start_time TIME(6) NOT NULL,
    end_time TIME(6) NOT NULL,
    consultation_minutes INT NOT NULL,
    active BIT(1) NOT NULL DEFAULT b'1',
    CONSTRAINT fk_schedule_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT chk_schedule_day CHECK (day_of_week IN ('MONDAY','TUESDAY','WEDNESDAY','THURSDAY','FRIDAY','SATURDAY','SUNDAY')),
    CONSTRAINT chk_schedule_time CHECK (start_time < end_time),
    CONSTRAINT chk_schedule_duration CHECK (consultation_minutes BETWEEN 5 AND 120),
    INDEX idx_schedule_doctor_day (doctor_id, day_of_week, active)
);

CREATE TABLE doctor_schedule_breaks (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    schedule_id BIGINT NOT NULL,
    start_time TIME(6) NOT NULL,
    end_time TIME(6) NOT NULL,
    reason VARCHAR(255),
    CONSTRAINT fk_break_schedule FOREIGN KEY (schedule_id) REFERENCES doctor_schedules(id),
    CONSTRAINT chk_break_time CHECK (start_time < end_time),
    INDEX idx_break_schedule (schedule_id)
);

CREATE TABLE doctor_leaves (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    doctor_id BIGINT NOT NULL,
    start_date DATE NOT NULL,
    end_date DATE NOT NULL,
    reason VARCHAR(255),
    active BIT(1) NOT NULL DEFAULT b'1',
    CONSTRAINT fk_leave_doctor FOREIGN KEY (doctor_id) REFERENCES doctor(id),
    CONSTRAINT chk_leave_dates CHECK (start_date <= end_date),
    INDEX idx_leave_doctor_dates (doctor_id, start_date, end_date)
);

CREATE TABLE hospital_holidays (
    id BIGINT NOT NULL AUTO_INCREMENT PRIMARY KEY,
    holiday_date DATE NOT NULL UNIQUE,
    name VARCHAR(150) NOT NULL,
    active BIT(1) NOT NULL DEFAULT b'1'
);
