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
@RequestMapping("/prescriptions")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
public class PrescriptionController {
    private final PrescriptionService service;
    private final PrescriptionPdfService pdf;
    public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages) {}
    private <T> PageResponse<T> page(Page<T> p) { return new PageResponse<>(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages()); }
    private <T> ResponseEntity<API_Response<T>> result(HttpStatus status,T data) { return ResponseEntity.status(status).body(new API_Response<>(status.value(),true,"Success",LocalDateTime.now(),data)); }
    @PostMapping
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> create(@Valid @RequestBody PrescriptionCreateRequest request) { return result(HttpStatus.CREATED,service.create(request)); }
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> update(@PathVariable Long id,@Valid @RequestBody PrescriptionUpdateRequest request) { return result(HttpStatus.OK,service.update(id,request)); }
    @PatchMapping("/{id}/issue")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> issue(@PathVariable Long id,@Valid @RequestBody PrescriptionVersionRequest request) { return result(HttpStatus.OK,service.issue(id,request.version())); }
    @PatchMapping("/{id}/cancel")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> cancel(@PathVariable Long id,@Valid @RequestBody PrescriptionCancelRequest request) { return result(HttpStatus.OK,service.cancel(id,request)); }
    @GetMapping("/{id}")
    public ResponseEntity<?> get(@PathVariable Long id) { return result(HttpStatus.OK,service.get(id)); }
    @GetMapping
    public ResponseEntity<?> list(@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return result(HttpStatus.OK,page(service.list(page,size))); }
    @GetMapping("/{id}/history")
    @PreAuthorize("hasRole('DOCTOR')")
    public ResponseEntity<?> history(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size) { return result(HttpStatus.OK,page(service.history(id,page,size))); }
    @GetMapping("/statistics")
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public ResponseEntity<?> statistics() { return result(HttpStatus.OK,service.statistics()); }
    @GetMapping("/{id}/pdf")
    public ResponseEntity<byte[]> download(@PathVariable Long id) {
        return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore()).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename("prescription-"+id+".pdf").build().toString()).body(pdf.generate(id));
    }
}
