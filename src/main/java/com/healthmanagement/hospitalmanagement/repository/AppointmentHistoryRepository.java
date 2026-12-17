package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;
public interface AppointmentHistoryRepository extends JpaRepository<AppointmentHistory,Long> {
 List<AppointmentHistory> findByAppointment_IdOrderByCreatedAtAscIdAsc(Long appointmentId);
}
