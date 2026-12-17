package com.healthmanagement.hospitalmanagement.repository;

import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import org.springframework.data.domain.*;
import jakarta.persistence.LockModeType;
import java.time.*;
import java.util.*;
public interface AppointmentRepository extends JpaRepository<Appointment,Long> {
 Optional<Appointment> findByReference(String reference);
 @Lock(LockModeType.PESSIMISTIC_WRITE)
 @Query("select a from Appointment a where a.id = :id")
 Optional<Appointment> findByIdForUpdate(@Param("id") Long id);
 @Query("select a from Appointment a where a.doctor.id = :doctorId and a.appointmentDate = :date and a.startTime < :end and a.endTime > :start and a.status in :statuses")
 List<Appointment> findDoctorConflicts(@Param("doctorId") Long doctorId,@Param("date") LocalDate date,@Param("start") LocalTime start,@Param("end") LocalTime end,@Param("statuses") Collection<AppointmentStatus> statuses);
 @Query("select a from Appointment a where a.patient.id = :patientId and a.appointmentDate = :date and a.startTime < :end and a.endTime > :start and a.status in :statuses")
 List<Appointment> findPatientConflicts(@Param("patientId") Long patientId,@Param("date") LocalDate date,@Param("start") LocalTime start,@Param("end") LocalTime end,@Param("statuses") Collection<AppointmentStatus> statuses);
 Page<Appointment> findByPatient_Id(Long patientId,Pageable pageable);
 Page<Appointment> findByDoctor_Id(Long doctorId,Pageable pageable);
 List<Appointment> findByDoctor_IdAndAppointmentDateOrderByStartTimeAsc(Long doctorId,LocalDate appointmentDate);
 long countByAppointmentDateBetweenAndStatus(LocalDate from,LocalDate to,AppointmentStatus status);
 long countByDoctor_IdAndAppointmentDateBetweenAndStatus(Long doctorId,LocalDate from,LocalDate to,AppointmentStatus status);
}
