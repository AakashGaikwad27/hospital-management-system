package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.DoctorLeave;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface DoctorLeaveRepository extends JpaRepository<DoctorLeave, Long> {
    List<DoctorLeave> findByDoctor_IdOrderByStartDateAsc(Long doctorId);
List<DoctorLeave> findByDoctor_IdAndActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(Long doctorId, LocalDate end, LocalDate start);
}
