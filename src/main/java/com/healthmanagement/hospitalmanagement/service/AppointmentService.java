package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT','RECEPTIONIST')")
public class AppointmentService {
    private final AppointmentRepository appointments;
    private final jakarta.persistence.EntityManager entityManager;
    private final AppointmentHistoryRepository history;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final UserRepository users;
    private final DoctorAvailabilityService availability;
    private final AppointmentReferenceGenerator references;
    private final AppointmentNotificationService notifications;
    private static final Set<AppointmentStatus> BLOCKING = Collections.unmodifiableSet(EnumSet.of(AppointmentStatus.PENDING, AppointmentStatus.CONFIRMED, AppointmentStatus.CHECKED_IN, AppointmentStatus.IN_PROGRESS, AppointmentStatus.COMPLETED));

    private User actor() {
        return users.findByEmailIgnoreCase(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new AccessDeniedException("Account unavailable"));
    }
    private Long patientId(User u) { return patients.findByUser_Id(u.getId()).orElseThrow(() -> new AccessDeniedException("Patient profile not linked")).getId(); }
    private Long doctorId(User u) { return doctors.findByUser_Id(u.getId()).orElseThrow(() -> new AccessDeniedException("Doctor profile not linked")).getId(); }
    private void require(boolean ok,String message) { if(!ok) throw new BusinessRuleException(message); }
    private void permit(boolean ok) { if(!ok) throw new AccessDeniedException("Appointment access denied"); }
    private boolean staff(User u) { return u.getRole()==role.ADMIN || u.getRole()==role.RECEPTIONIST; }
    private void own(User u,Appointment a) { permit(staff(u) || (u.getRole()==role.PATIENT && patientId(u).equals(a.getPatient().getId())) || (u.getRole()==role.DOCTOR && doctorId(u).equals(a.getDoctor().getId()))); }
    private Appointment find(Long id) { return appointments.findById(id).orElseThrow(() -> new ResourceNotFound("Appointment not found")); }
    private Doctor lockDoctor(Long id) { return doctors.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFound("Doctor not found")); }
    private Patient lockPatient(Long id) { return patients.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFound("Patient not found")); }
    private Appointment lock(Long id,User u) {
        var initial=find(id); own(u,initial);
        lockDoctor(initial.getDoctor().getId()); lockPatient(initial.getPatient().getId());
        var locked=appointments.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFound("Appointment not found"));
        entityManager.refresh(locked,jakarta.persistence.LockModeType.PESSIMISTIC_WRITE); own(u,locked); return locked;
    }
    private LocalDateTime now() { return LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
    private boolean future(Appointment a) { return LocalDateTime.of(a.getAppointmentDate(),a.getStartTime()).isAfter(now()); }
    private boolean editable(Appointment a) { return a.getStatus()==AppointmentStatus.PENDING || a.getStatus()==AppointmentStatus.CONFIRMED; }
    private DoctorAvailabilityResponse.Slot slot(Long doctor,Long patient,LocalDate date,LocalTime start) {
        var slot=availability.getAvailability(doctor,date).slots().stream().filter(s -> s.startTime().equals(start)).findFirst().orElseThrow(() -> new BusinessRuleException("Requested slot unavailable"));
        require(appointments.findDoctorConflicts(doctor,date,start,slot.endTime(),BLOCKING).isEmpty(),"Doctor already booked");
        require(appointments.findPatientConflicts(patient,date,start,slot.endTime(),BLOCKING).isEmpty(),"Patient already booked");
        return slot;
    }
    private AppointmentResponse response(Appointment a) { return new AppointmentResponse(a.getId(),a.getReference(),a.getDoctor().getId(),a.getPatient().getId(),a.getAppointmentDate(),a.getStartTime(),a.getEndTime(),a.getStatus(),a.getConsultationFee(),a.getReason(),a.getCreatedAt(),a.getUpdatedAt()); }
    private void record(Appointment a,User u,AppointmentAction action,AppointmentResponse old,String reason) {
        var h=new AppointmentHistory(); h.setAppointment(a); h.setActor(u); h.setAction(action);
        if(old!=null) { h.setOldStatus(old.status()); h.setOldDate(old.appointmentDate()); h.setOldStart(old.startTime()); h.setOldEnd(old.endTime()); }
        h.setNewStatus(a.getStatus()); h.setNewDate(a.getAppointmentDate()); h.setNewStart(a.getStartTime()); h.setNewEnd(a.getEndTime()); h.setReason(reason); history.save(h);
        notifications.afterCommit(a.getPatient().getEmail(), a.getReference(), a.getStatus(), a.getAppointmentDate(), a.getStartTime());
    }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public AppointmentResponse book(AppointmentBookingRequest r) {
        var u=actor(); Long pid=r.patientId();
        if(u.getRole()==role.PATIENT) { Long own=patientId(u); permit(pid==null || own.equals(pid)); pid=own; }
        require(pid!=null,"Patient ID required");
        var d=lockDoctor(r.doctorId()); var p=lockPatient(pid);
        require(p.getStatus()==patientstatus.ACTIVE,"Patient unavailable");
        var s=slot(d.getId(),pid,r.appointmentDate(),r.startTime());
        var a=new Appointment(); a.setReference(references.generate()); a.setDoctor(d); a.setPatient(p); a.setAppointmentDate(r.appointmentDate()); a.setStartTime(s.startTime()); a.setEndTime(s.endTime()); a.setConsultationFee(d.getConsultationfee()); a.setReason(r.reason()); a.setStatus(AppointmentStatus.PENDING);
        appointments.saveAndFlush(a); record(a,u,AppointmentAction.BOOKED,null,r.reason()); return response(a);
    }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public AppointmentResponse reschedule(Long id,AppointmentRescheduleRequest r) {
        var u=actor(); var a=lock(id,u); require(editable(a)&&future(a),"Appointment cannot be rescheduled");
        require(a.getPatient().getStatus()==patientstatus.ACTIVE,"Patient unavailable");
        require(!a.getAppointmentDate().equals(r.appointmentDate()) || !a.getStartTime().equals(r.startTime()),"Choose a different slot");
        var old=response(a);
        a.setStatus(AppointmentStatus.CANCELLED); appointments.flush();
        var s=slot(a.getDoctor().getId(),a.getPatient().getId(),r.appointmentDate(),r.startTime());
        a.setAppointmentDate(r.appointmentDate()); a.setStartTime(s.startTime()); a.setEndTime(s.endTime()); a.setStatus(AppointmentStatus.PENDING);
        appointments.saveAndFlush(a); record(a,u,AppointmentAction.RESCHEDULED,old,r.reason()); return response(a);
    }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public AppointmentResponse cancel(Long id,AppointmentCancellationRequest r) {
        var u=actor(); var a=lock(id,u); require(editable(a)&&future(a),"Appointment cannot be cancelled");
        var old=response(a); a.setStatus(AppointmentStatus.CANCELLED); appointments.saveAndFlush(a); record(a,u,AppointmentAction.CANCELLED,old,r.reason()); return response(a);
    }
    @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public AppointmentResponse changeStatus(Long id,AppointmentStatusRequest r) {
        var u=actor(); var a=lock(id,u); var old=response(a); var next=r.status();
        boolean sameDay=a.getAppointmentDate().equals(now().toLocalDate());
        switch(next) {
            case CONFIRMED -> require(a.getStatus()==AppointmentStatus.PENDING && future(a),"Cannot confirm appointment");
            case CHECKED_IN -> { permit(staff(u)); require(a.getStatus()==AppointmentStatus.CONFIRMED && sameDay,"Cannot check in appointment"); }
            case IN_PROGRESS -> { permit(u.getRole()==role.DOCTOR); require(a.getStatus()==AppointmentStatus.CHECKED_IN && sameDay,"Cannot start consultation"); }
            case COMPLETED -> { permit(u.getRole()==role.DOCTOR); require(a.getStatus()==AppointmentStatus.IN_PROGRESS,"Cannot complete appointment"); }
            case NO_SHOW -> require(editable(a) && !LocalDateTime.of(a.getAppointmentDate(),a.getEndTime()).isAfter(now()),"Cannot mark no-show before slot ends");
            default -> throw new BusinessRuleException("Invalid status transition");
        }
        a.setStatus(next); appointments.saveAndFlush(a); record(a,u,AppointmentAction.STATUS_CHANGED,old,r.reason()); return response(a);
    }
    public AppointmentResponse get(Long id) { var a=find(id); own(actor(),a); return response(a); }
    public Page<AppointmentResponse> list(Pageable pageable) {
        var u=actor(); return switch(u.getRole()) {
            case ADMIN, RECEPTIONIST -> appointments.findAll(pageable).map(this::response);
            case PATIENT -> appointments.findByPatient_Id(patientId(u),pageable).map(this::response);
            case DOCTOR -> appointments.findByDoctor_Id(doctorId(u),pageable).map(this::response);
        };
    }
    public List<AppointmentHistoryResponse> getHistory(Long id) {
        own(actor(),find(id)); return history.findByAppointment_IdOrderByCreatedAtAscIdAsc(id).stream().map(h -> new AppointmentHistoryResponse(h.getId(),h.getActor().getId(),h.getAction(),h.getOldStatus(),h.getNewStatus(),h.getOldDate(),h.getOldStart(),h.getOldEnd(),h.getNewDate(),h.getNewStart(),h.getNewEnd(),h.getReason(),h.getCreatedAt())).toList();
    }
    @PreAuthorize("hasRole('DOCTOR')")
    public List<AppointmentResponse> daily(LocalDate date) {
        return appointments.findByDoctor_IdAndAppointmentDateOrderByStartTimeAsc(doctorId(actor()),date).stream().map(this::response).toList();
    }
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Map<AppointmentStatus,Long> statistics(LocalDate from, LocalDate to) {
        require(from != null && to != null && !to.isBefore(from) && java.time.temporal.ChronoUnit.DAYS.between(from,to)<=366,"Invalid date range");
        var u=actor();
        Long doctor=u.getRole()==role.DOCTOR ? doctorId(u) : null;
        Map<AppointmentStatus,Long> result=new EnumMap<>(AppointmentStatus.class);
        for(var status:AppointmentStatus.values()) result.put(status,doctor==null ? appointments.countByAppointmentDateBetweenAndStatus(from,to,status) : appointments.countByDoctor_IdAndAppointmentDateBetweenAndStatus(doctor,from,to,status));
        return result;
    }
}
