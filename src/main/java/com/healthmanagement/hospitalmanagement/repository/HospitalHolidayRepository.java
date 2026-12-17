package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.HospitalHoliday;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface HospitalHolidayRepository extends JpaRepository<HospitalHoliday, Long> {
    List<HospitalHoliday> findAllByOrderByHolidayDateAsc();
Optional<HospitalHoliday> findByHolidayDate(LocalDate date);
}
