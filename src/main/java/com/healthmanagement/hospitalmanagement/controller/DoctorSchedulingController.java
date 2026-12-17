package com.healthmanagement.hospitalmanagement.controller;
import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.*;
import java.util.List;

@RestController
@RequestMapping("/scheduling")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class DoctorSchedulingController {
    private final DoctorSchedulingService service;
    private final DoctorAvailabilityService availability;
    private <T> ResponseEntity<API_Response<T>> result(HttpStatus status, T data) {
        return ResponseEntity.status(status).body(new API_Response<>(status.value(),true,"Success",LocalDateTime.now(),data));
    }
    @GetMapping("/doctors/{doctorId}/schedules")
    public ResponseEntity<API_Response<List<DoctorScheduleResponse>>> schedules(@PathVariable Long doctorId) { return result(HttpStatus.OK, service.getSchedules(doctorId)); }
    @PostMapping("/doctors/{doctorId}/schedules")
    public ResponseEntity<API_Response<DoctorScheduleResponse>> create(@PathVariable Long doctorId, @Valid @RequestBody DoctorScheduleRequest request) { return result(HttpStatus.CREATED, service.createSchedule(doctorId,request)); }
    @PutMapping("/doctors/{doctorId}/schedules/{id}")
    public ResponseEntity<API_Response<DoctorScheduleResponse>> update(@PathVariable Long doctorId, @PathVariable Long id, @Valid @RequestBody DoctorScheduleRequest request) { return result(HttpStatus.OK, service.updateSchedule(doctorId,id,request)); }
    @PatchMapping("/doctors/{doctorId}/schedules/{id}/active")
    public ResponseEntity<API_Response<DoctorScheduleResponse>> active(@PathVariable Long doctorId, @PathVariable Long id, @RequestParam boolean active) { return result(HttpStatus.OK, service.setScheduleActive(doctorId,id,active)); }
    @PostMapping("/doctors/{doctorId}/schedules/{scheduleId}/breaks")
    public ResponseEntity<API_Response<ScheduleBreakResponse>> addBreak(@PathVariable Long doctorId, @PathVariable Long scheduleId, @Valid @RequestBody ScheduleBreakRequest request) { return result(HttpStatus.CREATED, service.addBreak(doctorId,scheduleId,request)); }
    @PutMapping("/doctors/{doctorId}/schedules/{scheduleId}/breaks/{id}")
    public ResponseEntity<API_Response<ScheduleBreakResponse>> updateBreak(@PathVariable Long doctorId, @PathVariable Long scheduleId, @PathVariable Long id, @Valid @RequestBody ScheduleBreakRequest request) { return result(HttpStatus.OK, service.updateBreak(doctorId,scheduleId,id,request)); }
    @GetMapping("/doctors/{doctorId}/leaves")
    public ResponseEntity<API_Response<List<DoctorLeaveResponse>>> leaves(@PathVariable Long doctorId) { return result(HttpStatus.OK, service.getLeaves(doctorId)); }
    @PostMapping("/doctors/{doctorId}/leaves")
    public ResponseEntity<API_Response<DoctorLeaveResponse>> createLeave(@PathVariable Long doctorId, @Valid @RequestBody DoctorLeaveRequest request) { return result(HttpStatus.CREATED, service.createLeave(doctorId,request)); }
    @PutMapping("/doctors/{doctorId}/leaves/{id}")
    public ResponseEntity<API_Response<DoctorLeaveResponse>> updateLeave(@PathVariable Long doctorId, @PathVariable Long id, @Valid @RequestBody DoctorLeaveRequest request) { return result(HttpStatus.OK, service.updateLeave(doctorId,id,request)); }
    @PatchMapping("/doctors/{doctorId}/leaves/{id}/active")
    public ResponseEntity<API_Response<DoctorLeaveResponse>> activeLeave(@PathVariable Long doctorId, @PathVariable Long id, @RequestParam boolean active) { return result(HttpStatus.OK, service.setLeaveActive(doctorId,id,active)); }
    @GetMapping("/holidays")
    public ResponseEntity<API_Response<List<HospitalHolidayResponse>>> holidays() { return result(HttpStatus.OK, service.getHolidays()); }
    @PostMapping("/holidays")
    public ResponseEntity<API_Response<HospitalHolidayResponse>> createHoliday(@Valid @RequestBody HospitalHolidayRequest request) { return result(HttpStatus.CREATED, service.createHoliday(request)); }
    @PutMapping("/holidays/{id}")
    public ResponseEntity<API_Response<HospitalHolidayResponse>> updateHoliday(@PathVariable Long id, @Valid @RequestBody HospitalHolidayRequest request) { return result(HttpStatus.OK, service.updateHoliday(id,request)); }
    @PatchMapping("/holidays/{id}/active")
    public ResponseEntity<API_Response<HospitalHolidayResponse>> activeHoliday(@PathVariable Long id, @RequestParam boolean active) { return result(HttpStatus.OK, service.setHolidayActive(id,active)); }
    @GetMapping("/me/schedules")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<API_Response<List<DoctorScheduleResponse>>> mySchedules() { return result(HttpStatus.OK, service.getMySchedules()); }
    @GetMapping("/me/leaves")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<API_Response<List<DoctorLeaveResponse>>> myLeaves() { return result(HttpStatus.OK, service.getMyLeaves()); }
    @GetMapping("/doctors/{doctorId}/availability")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT','RECEPTIONIST')")
    public ResponseEntity<API_Response<DoctorAvailabilityResponse>> availability(@PathVariable Long doctorId, @RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date) { return result(HttpStatus.OK, availability.getAvailability(doctorId,date)); }
    @DeleteMapping("/doctors/{doctorId}/schedules/{scheduleId}/breaks/{id}")
    public ResponseEntity<API_Response<Void>> deleteBreak(@PathVariable Long doctorId, @PathVariable Long scheduleId, @PathVariable Long id) {
        service.deleteBreak(doctorId,scheduleId,id);
        return result(HttpStatus.OK,null);
    }
}
