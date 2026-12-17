package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.DoctorScheduleBreak;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.*;
import java.util.*;

public interface DoctorScheduleBreakRepository extends JpaRepository<DoctorScheduleBreak, Long> {
    List<DoctorScheduleBreak> findBySchedule_IdOrderByStartTimeAsc(Long scheduleId);
}
