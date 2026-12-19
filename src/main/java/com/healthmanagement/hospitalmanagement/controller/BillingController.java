package com.healthmanagement.hospitalmanagement.controller;
import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.Enum.InvoiceStatus;
import com.healthmanagement.hospitalmanagement.repository.UserRepository;
import com.healthmanagement.hospitalmanagement.service.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.*;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.List;
@RestController
@RequestMapping("/billing")
@RequiredArgsConstructor
public class BillingController {
    private final BillingService service;
    private final BillingPdfService pdf;
    private final UserRepository users;
    public record VersionRequest(@NotNull @PositiveOrZero Long version) {}
    public record PageResponse<T>(List<T> content,int page,int size,long totalElements,int totalPages) {}
    private Long actor(Authentication a) { return users.findByEmailIgnoreCase(a.getName()).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found")).getId(); }
    private Pageable pageable(int page,int size) { if(page<0 || size<1 || size>100) throw new IllegalArgumentException("Invalid pagination"); return PageRequest.of(page,size,Sort.by(Sort.Direction.DESC,"id")); }
    private <T> PageResponse<T> page(Page<T> p) { return new PageResponse<>(p.getContent(),p.getNumber(),p.getSize(),p.getTotalElements(),p.getTotalPages()); }
    private <T> ResponseEntity<API_Response<T>> result(HttpStatus status,T data) { return ResponseEntity.status(status).body(new API_Response<>(status.value(),true,"Success",LocalDateTime.now(),data)); }
    @PostMapping("/invoices") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<?> create(@Valid @RequestBody InvoiceCreateRequest r,Authentication a) { return result(HttpStatus.CREATED,service.createInvoice(r,actor(a))); }
    @PutMapping("/invoices/{id}") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<?> update(@PathVariable Long id,@Valid @RequestBody InvoiceUpdateRequest r,Authentication a) { return result(HttpStatus.OK,service.updateDraft(id,r,actor(a))); }
    @PatchMapping("/invoices/{id}/issue") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<?> issue(@PathVariable Long id,@Valid @RequestBody VersionRequest r,Authentication a) { return result(HttpStatus.OK,service.issueInvoice(id,r.version(),actor(a))); }
    @PatchMapping("/invoices/{id}/cancel") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> cancel(@PathVariable Long id,@Valid @RequestBody InvoiceCancelRequest r,Authentication a) { return result(HttpStatus.OK,service.cancelInvoice(id,r,actor(a))); }
    @PostMapping("/invoices/{id}/payments") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<?> pay(@PathVariable Long id,@Valid @RequestBody PaymentRequest r,Authentication a) { return result(HttpStatus.CREATED,service.recordPayment(id,r,actor(a))); }
    @PostMapping("/payments/{id}/refunds") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> refund(@PathVariable Long id,@Valid @RequestBody RefundRequest r,Authentication a) { return result(HttpStatus.CREATED,service.recordRefund(id,r,actor(a))); }
    @GetMapping("/invoices") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public ResponseEntity<?> list(@RequestParam(required=false) InvoiceStatus status,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication a) { return result(HttpStatus.OK,page(service.listInvoices(status,actor(a),pageable(page,size)))); }
    @GetMapping("/invoices/{id}") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public ResponseEntity<?> get(@PathVariable Long id,Authentication a) { return result(HttpStatus.OK,service.getInvoice(id,actor(a))); }
    @GetMapping("/invoices/{id}/payments") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public ResponseEntity<?> payments(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication a) { return result(HttpStatus.OK,page(service.listPayments(id,actor(a),pageable(page,size)))); }
    @GetMapping("/invoices/{id}/history") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    public ResponseEntity<?> history(@PathVariable Long id,@RequestParam(defaultValue="0") int page,@RequestParam(defaultValue="20") int size,Authentication a) { return result(HttpStatus.OK,page(service.getHistory(id,actor(a),pageable(page,size)))); }
    @GetMapping("/statistics") @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> stats(@RequestParam LocalDate from,@RequestParam LocalDate to,Authentication a) { return result(HttpStatus.OK,service.statistics(from,to,actor(a))); }
    @GetMapping("/invoices/{id}/pdf") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public ResponseEntity<byte[]> invoicePdf(@PathVariable Long id,Authentication a) { return download("invoice-"+id,pdf.invoice(id,actor(a))); }
    @GetMapping("/payments/{id}/pdf") @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST','PATIENT')")
    public ResponseEntity<byte[]> receipt(@PathVariable Long id,Authentication a) { return download("receipt-"+id,pdf.receipt(id,actor(a))); }
    private ResponseEntity<byte[]> download(String name,byte[] data) { return ResponseEntity.ok().contentType(MediaType.APPLICATION_PDF).cacheControl(CacheControl.noStore()).header(HttpHeaders.CONTENT_DISPOSITION,ContentDisposition.attachment().filename(name+".pdf").build().toString()).body(data); }
}
