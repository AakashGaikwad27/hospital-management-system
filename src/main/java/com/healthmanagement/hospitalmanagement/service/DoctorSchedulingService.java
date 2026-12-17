package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class DoctorSchedulingService {
    private final DoctorRepository doctors;
    private final UserRepository users;
    private final DoctorScheduleRepository schedules;
    private final DoctorScheduleBreakRepository breaks;
    private final DoctorLeaveRepository leaves;
    private final HospitalHolidayRepository holidays;

    private Long currentDoctorId() {
        String email = org.springframework.security.core.context.SecurityContextHolder.getContext().getAuthentication().getName();
        var user = users.findByEmailIgnoreCase(email).orElseThrow(() -> new ResourceNotFound("User not found"));
        return doctors.findByUser_Id(user.getId()).orElseThrow(() -> new ResourceNotFound("Doctor profile not linked")).getId();
    }
    @PreAuthorize("hasRole('DOCTOR')")
    public List<DoctorScheduleResponse> getMySchedules() { return getSchedules(currentDoctorId()); }
    @PreAuthorize("hasRole('DOCTOR')")
    public List<DoctorLeaveResponse> getMyLeaves() { return getLeaves(currentDoctorId()); }
    private Doctor lockDoctor(Long id) { return doctors.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFound("Doctor not found")); }
    private DoctorSchedule schedule(Long id) { return schedules.findById(id).orElseThrow(() -> new ResourceNotFound("Schedule not found")); }
    private DoctorLeave leave(Long id) { return leaves.findById(id).orElseThrow(() -> new ResourceNotFound("Leave not found")); }
    private HospitalHoliday holiday(Long id) { return holidays.findById(id).orElseThrow(() -> new ResourceNotFound("Holiday not found")); }
    private void require(boolean condition, String message) { if (!condition) throw new BusinessRuleException(message); }
    private boolean overlaps(LocalTime a, LocalTime b, LocalTime c, LocalTime d) { return a.isBefore(d) && c.isBefore(b); }
    private void times(LocalTime start, LocalTime end) { require(start != null && end != null && start.isBefore(end), "Invalid time range"); require(start.getSecond()==0 && start.getNano()==0 && end.getSecond()==0 && end.getNano()==0, "Use whole-minute times"); }
    private ScheduleBreakResponse response(DoctorScheduleBreak b) { return new ScheduleBreakResponse(b.getId(), b.getSchedule().getId(), b.getStartTime(), b.getEndTime(), b.getReason()); }
    private DoctorScheduleResponse response(DoctorSchedule s) { return new DoctorScheduleResponse(s.getId(), s.getDoctor().getId(), s.getDayOfWeek(), s.getStartTime(), s.getEndTime(), s.getConsultationMinutes(), s.isActive(), breaks.findBySchedule_IdOrderByStartTimeAsc(s.getId()).stream().map(this::response).toList()); }
    private DoctorLeaveResponse response(DoctorLeave l) { return new DoctorLeaveResponse(l.getId(), l.getDoctor().getId(), l.getStartDate(), l.getEndDate(), l.getReason(), l.isActive()); }
    private HospitalHolidayResponse response(HospitalHoliday h) { return new HospitalHolidayResponse(h.getId(), h.getHolidayDate(), h.getName(), h.isActive()); }
    private void validateSchedule(DoctorSchedule s, DoctorScheduleRequest r) {
        times(r.startTime(), r.endTime());
        require(r.dayOfWeek()!=null && r.consultationMinutes()!=null && r.consultationMinutes()>=5 && r.consultationMinutes()<=120, "Invalid schedule configuration");
        require(Duration.between(r.startTime(),r.endTime()).toMinutes()>=r.consultationMinutes(), "Shift shorter than consultation");
        for (DoctorSchedule other : schedules.findByDoctor_IdAndDayOfWeekAndActiveTrue(s.getDoctor().getId(),r.dayOfWeek())) {
            require(Objects.equals(other.getId(),s.getId()) || !overlaps(r.startTime(),r.endTime(),other.getStartTime(),other.getEndTime()), "Overlapping shift");
        }
        if(s.getId()!=null) for(var b: breaks.findBySchedule_IdOrderByStartTimeAsc(s.getId())) require(!b.getStartTime().isBefore(r.startTime()) && !b.getEndTime().isAfter(r.endTime()), "Existing break outside new shift");
        s.setDayOfWeek(r.dayOfWeek()); s.setStartTime(r.startTime()); s.setEndTime(r.endTime()); s.setConsultationMinutes(r.consultationMinutes());
    }
    public List<DoctorScheduleResponse> getSchedules(Long doctorId) { return schedules.findByDoctor_IdOrderByDayOfWeekAscStartTimeAsc(doctorId).stream().map(this::response).toList(); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public DoctorScheduleResponse createSchedule(Long doctorId, DoctorScheduleRequest r) { var s=new DoctorSchedule(); s.setDoctor(lockDoctor(doctorId)); validateSchedule(s,r); return response(schedules.save(s)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public DoctorScheduleResponse updateSchedule(Long doctorId, Long id, DoctorScheduleRequest r) { lockDoctor(doctorId); var s=schedule(id); require(s.getDoctor().getId().equals(doctorId), "Schedule belongs to another doctor"); validateSchedule(s,r); return response(schedules.save(s)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public DoctorScheduleResponse setScheduleActive(Long doctorId, Long id, boolean active) { lockDoctor(doctorId); var s=schedule(id); require(s.getDoctor().getId().equals(doctorId), "Schedule belongs to another doctor"); if(active) validateSchedule(s,new DoctorScheduleRequest(s.getDayOfWeek(),s.getStartTime(),s.getEndTime(),s.getConsultationMinutes())); s.setActive(active); return response(schedules.save(s)); }
    private DoctorSchedule ownedSchedule(Long doctorId, Long id) { lockDoctor(doctorId); var s=schedule(id); require(s.getDoctor().getId().equals(doctorId), "Schedule belongs to another doctor"); return s; }
    private void validateBreak(DoctorSchedule s, DoctorScheduleBreak b, ScheduleBreakRequest r) { times(r.startTime(),r.endTime()); require(!r.startTime().isBefore(s.getStartTime()) && !r.endTime().isAfter(s.getEndTime()), "Break outside shift"); for(var other:breaks.findBySchedule_IdOrderByStartTimeAsc(s.getId())) require(Objects.equals(other.getId(),b.getId()) || !overlaps(r.startTime(),r.endTime(),other.getStartTime(),other.getEndTime()), "Overlapping break"); b.setStartTime(r.startTime()); b.setEndTime(r.endTime()); b.setReason(r.reason()); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public ScheduleBreakResponse addBreak(Long doctorId, Long scheduleId, ScheduleBreakRequest r) { var s=ownedSchedule(doctorId,scheduleId); var b=new DoctorScheduleBreak(); b.setSchedule(s); validateBreak(s,b,r); return response(breaks.save(b)); }
    private DoctorScheduleBreak ownedBreak(Long scheduleId, Long id) { var b=breaks.findById(id).orElseThrow(()->new ResourceNotFound("Break not found")); require(b.getSchedule().getId().equals(scheduleId), "Break belongs to another schedule"); return b; }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public ScheduleBreakResponse updateBreak(Long doctorId, Long scheduleId, Long id, ScheduleBreakRequest r) { var s=ownedSchedule(doctorId,scheduleId); var b=ownedBreak(scheduleId,id); validateBreak(s,b,r); return response(breaks.save(b)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public void deleteBreak(Long doctorId, Long scheduleId, Long id) { ownedSchedule(doctorId,scheduleId); breaks.delete(ownedBreak(scheduleId,id)); }
    public List<DoctorLeaveResponse> getLeaves(Long doctorId) { return leaves.findByDoctor_IdOrderByStartDateAsc(doctorId).stream().map(this::response).toList(); }
    private void validateLeave(DoctorLeave l, DoctorLeaveRequest r) { require(r.startDate()!=null && r.endDate()!=null && !r.endDate().isBefore(r.startDate()), "Invalid leave dates"); for(var other:leaves.findByDoctor_IdAndActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(l.getDoctor().getId(),r.endDate(),r.startDate())) require(Objects.equals(other.getId(),l.getId()), "Overlapping leave"); l.setStartDate(r.startDate()); l.setEndDate(r.endDate()); l.setReason(r.reason()); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public DoctorLeaveResponse createLeave(Long doctorId, DoctorLeaveRequest r) { var l=new DoctorLeave(); l.setDoctor(lockDoctor(doctorId)); validateLeave(l,r); return response(leaves.save(l)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public DoctorLeaveResponse updateLeave(Long doctorId, Long id, DoctorLeaveRequest r) { lockDoctor(doctorId); var l=leave(id); require(l.getDoctor().getId().equals(doctorId), "Leave belongs to another doctor"); validateLeave(l,r); return response(leaves.save(l)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public DoctorLeaveResponse setLeaveActive(Long doctorId, Long id, boolean active) { lockDoctor(doctorId); var l=leave(id); require(l.getDoctor().getId().equals(doctorId), "Leave belongs to another doctor"); if(active) validateLeave(l,new DoctorLeaveRequest(l.getStartDate(),l.getEndDate(),l.getReason())); l.setActive(active); return response(leaves.save(l)); }
    public List<HospitalHolidayResponse> getHolidays() { return holidays.findAllByOrderByHolidayDateAsc().stream().map(this::response).toList(); }
    private void validateHoliday(HospitalHoliday h, HospitalHolidayRequest r) { require(r.holidayDate()!=null && r.name()!=null && !r.name().isBlank() && r.name().length()<=150,"Invalid holiday"); holidays.findByHolidayDate(r.holidayDate()).ifPresent(other -> require(Objects.equals(other.getId(),h.getId()), "Holiday date already exists")); h.setHolidayDate(r.holidayDate()); h.setName(r.name().trim()); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public HospitalHolidayResponse createHoliday(HospitalHolidayRequest r) { var h=new HospitalHoliday(); validateHoliday(h,r); return response(holidays.save(h)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public HospitalHolidayResponse updateHoliday(Long id, HospitalHolidayRequest r) { var h=holiday(id); validateHoliday(h,r); return response(holidays.save(h)); }
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public HospitalHolidayResponse setHolidayActive(Long id, boolean active) { var h=holiday(id); h.setActive(active); return response(holidays.save(h)); }
}
