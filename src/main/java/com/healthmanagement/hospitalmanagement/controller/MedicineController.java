package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.service.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.*;
import org.springframework.data.domain.Page;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/medicines")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
public class MedicineController {
    private final MedicineService service;
    public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages) {}
    private <T> PageResponse<T> page(Page<T> p) { return new PageResponse<>(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages()); }
    private <T> ResponseEntity<API_Response<T>> result(HttpStatus status,T data) { return ResponseEntity.status(status).body(new API_Response<>(status.value(),true,"Success",LocalDateTime.now(),data)); }
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> create(@Valid @RequestBody MedicineRequest request) { return result(HttpStatus.CREATED,service.create(request)); }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> update(@PathVariable Long id,@Valid @RequestBody MedicineUpdateRequest request) { return result(HttpStatus.OK,service.update(id,request)); }
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) { return result(HttpStatus.OK,service.get(id)); }
    @GetMapping
    public ResponseEntity<?> list(@RequestParam(required=false) String search,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return result(HttpStatus.OK,page(service.list(search,page,size))); }
    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> all(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return result(HttpStatus.OK,page(service.listAll(page,size))); }
}
