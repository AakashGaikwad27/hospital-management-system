package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.DoctorSchedule;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface DoctorScheduleRepository extends JpaRepository<DoctorSchedule, Long> {
    List<DoctorSchedule> findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(Long doctorId);
List<DoctorSchedule> findByDoctor_IdAndDayOfWeekAndActiveTrue(Long doctorId, DayOfWeek day);
}
