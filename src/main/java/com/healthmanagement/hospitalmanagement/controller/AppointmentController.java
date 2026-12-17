package com.healthmanagement.hospitalmanagement.controller;
import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.service.AppointmentService;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.data.domain.*;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.*;
@RestController
@RequestMapping("/appointments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT','RECEPTIONIST')")
public class AppointmentController {
    private final AppointmentService service;
    private <T> ResponseEntity<API_Response<T>> result(HttpStatus status,T data) {
        return ResponseEntity.status(status).body(new API_Response<>(status.value(),true,"Success",LocalDateTime.now(),data));
    }
    @PostMapping
    public ResponseEntity<?> book(@Valid @RequestBody AppointmentBookingRequest request) { return result(HttpStatus.CREATED,service.book(request)); }
    @GetMapping
    public ResponseEntity<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) {
        if(page<0 || size<1 || size>100) throw new BusinessRuleException("Invalid pagination");
        var data=service.list(PageRequest.of(page,size,Sort.by(Sort.Order.desc("appointmentDate"),Sort.Order.desc("startTime"),Sort.Order.desc("id"))));
        return result(HttpStatus.OK, new AppointmentPageResponse(data.getContent(),data.getNumber(),data.getSize(),data.getTotalElements(),data.getTotalPages()));
    }
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) { return result(HttpStatus.OK,service.get(id)); }
    @GetMapping("/{id}/history")
    public ResponseEntity<?> history(@PathVariable Long id) { return result(HttpStatus.OK,service.getHistory(id)); }
    @PatchMapping("/{id}/cancel")
    public ResponseEntity<?> cancel(@PathVariable Long id,@Valid @RequestBody AppointmentCancellationRequest request) { return result(HttpStatus.OK,service.cancel(id,request)); }
    @PatchMapping("/{id}/reschedule")
    public ResponseEntity<?> reschedule(@PathVariable Long id,@Valid @RequestBody AppointmentRescheduleRequest request) { return result(HttpStatus.OK,service.reschedule(id,request)); }
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> status(@PathVariable Long id,@Valid @RequestBody AppointmentStatusRequest request) { return result(HttpStatus.OK,service.changeStatus(id,request)); }
    @GetMapping("/me/daily")
    public ResponseEntity<?> daily(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate date) { return result(HttpStatus.OK,service.daily(date)); }
    @GetMapping("/statistics")
    public ResponseEntity<?> statistics(@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate from,@RequestParam @DateTimeFormat(iso=DateTimeFormat.ISO.DATE) LocalDate to) { return result(HttpStatus.OK,service.statistics(from,to)); }
}
