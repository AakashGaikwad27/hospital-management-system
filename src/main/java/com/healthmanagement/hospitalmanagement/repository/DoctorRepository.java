package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DoctorRepository extends JpaRepository<Doctor,Long> {
}
