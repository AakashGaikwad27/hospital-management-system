package com.healthmanagement.hospitalmanagement.service;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;
import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.*;
import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;

@Service
public class BillingService {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private final InvoiceRepository invoices;
    private final InvoiceItemRepository items;
    private final PaymentRepository payments;
    private final RefundRepository refunds;
    private final BillingHistoryRepository history;
    private final AppointmentRepository appointments;
    private final UserRepository users;
    private final PatientRepository patients;
    private final InvoiceReferenceGenerator invoiceReferences;
    private final PaymentReferenceGenerator paymentReferences;
    private final RefundReferenceGenerator refundReferences;
    private final ObjectMapper mapper;

    public BillingService(InvoiceRepository invoices, InvoiceItemRepository items, PaymentRepository payments,
            RefundRepository refunds, BillingHistoryRepository history, AppointmentRepository appointments,
            UserRepository users, PatientRepository patients, InvoiceReferenceGenerator invoiceReferences,
            PaymentReferenceGenerator paymentReferences, RefundReferenceGenerator refundReferences,
            ObjectMapper mapper) {
        this.invoices=invoices; this.items=items; this.payments=payments; this.refunds=refunds;
        this.history=history; this.appointments=appointments; this.users=users; this.patients=patients;
        this.invoiceReferences=invoiceReferences; this.paymentReferences=paymentReferences;
        this.refundReferences=refundReferences; this.mapper=mapper;
    }

    @Transactional
    public InvoiceResponse createInvoice(InvoiceCreateRequest request, Long actorId) {
        User actor=requireStaff(actorId);
        Appointment appointment=appointments.findByIdForUpdate(request.appointmentId()).orElseThrow(() -> new com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound("Appointment not found"));
        if (appointment.getStatus()!=AppointmentStatus.COMPLETED) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Invoice can only be created for a completed appointment");
        if (invoices.existsByAppointment_IdAndStatusNot(appointment.getId(), InvoiceStatus.CANCELLED)) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("An active invoice already exists for this appointment");
        Invoice invoice=new Invoice(); invoice.setReference(invoiceReferences.generate()); invoice.setAppointment(appointment);
        invoice.setStatus(InvoiceStatus.DRAFT); invoice.setCurrency("INR");
        InvoiceItem consultation=new InvoiceItem(); consultation.setInvoice(invoice); consultation.setType(InvoiceItemType.CONSULTATION);
        consultation.setDescription("Consultation fee - Appointment "+appointment.getReference()); consultation.setQuantity(1);
        consultation.setUnitPrice(money(appointment.getConsultationFee())); consultation.setAmount(money(appointment.getConsultationFee())); invoice.getItems().add(consultation);
        addRequestedItems(invoice,request.items()); recalculate(invoice,request.discountAmount(),request.taxRate());
        Invoice saved=invoices.saveAndFlush(invoice); audit(saved,actor,BillingAction.CREATED,null,null,snapshot(saved)); return response(saved);
    }

    @Transactional
    public InvoiceResponse updateDraft(Long invoiceId, InvoiceUpdateRequest request, Long actorId) {
        User actor=requireStaff(actorId); Invoice invoice=lockInvoice(invoiceId);
        if(invoice.getStatus()!=InvoiceStatus.DRAFT) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Only draft invoices can be updated");
        if(invoice.getVersion()!=request.version()) throw new jakarta.persistence.OptimisticLockException("Invoice version conflict");
        String before=snapshot(invoice);
        invoice.getItems().removeIf(x -> x.getType()==InvoiceItemType.SERVICE);
        addRequestedItems(invoice,request.items()); recalculate(invoice,request.discountAmount(),request.taxRate());
        Invoice saved=invoices.saveAndFlush(invoice); audit(saved,actor,BillingAction.UPDATED,"Draft invoice updated",before,snapshot(saved)); return response(saved);
    }

    @Transactional
    public InvoiceResponse issueInvoice(Long invoiceId, Long version, Long actorId) {
        User actor=requireStaff(actorId); Invoice invoice=lockInvoice(invoiceId);
        if(invoice.getStatus()!=InvoiceStatus.DRAFT) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Only draft invoices can be issued");
        if(invoice.getVersion()!=version) throw new jakarta.persistence.OptimisticLockException("Invoice version conflict");
        if(invoice.getItems().isEmpty() || invoice.getTotalAmount().compareTo(ZERO)<=0) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Invoice total must be greater than zero");
        invoice.setStatus(InvoiceStatus.UNPAID); invoice.setIssuedAt(now());
        Invoice saved=invoices.saveAndFlush(invoice); audit(saved,actor,BillingAction.ISSUED,null,null,snapshot(saved)); return response(saved);
    }

    @Transactional
    public PaymentResponse recordPayment(Long invoiceId, PaymentRequest request, Long actorId) {
        User actor=requireStaff(actorId);
        Optional<Payment> duplicate=payments.findByIdempotencyKey(request.idempotencyKey());
        if(duplicate.isPresent()) { Payment existing=duplicate.get(); if(!Objects.equals(existing.getInvoice().getId(),invoiceId) || existing.getAmount().compareTo(request.amount())!=0 || existing.getMethod()!=request.method() || !Objects.equals(existing.getExternalReference(),trim(request.externalReference()))) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Idempotency key already used for another payment"); return paymentResponse(existing); }
        Invoice invoice=lockInvoice(invoiceId);
        if(invoice.getStatus()==InvoiceStatus.DRAFT || invoice.getStatus()==InvoiceStatus.CANCELLED) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Payments are not allowed for this invoice");
        if(invoice.getVersion()!=request.version()) throw new jakarta.persistence.OptimisticLockException("Invoice version conflict");
        BigDecimal amount=money(request.amount());
        if(amount.compareTo(invoice.getBalanceAmount())>0) throw new IllegalArgumentException("Payment exceeds outstanding balance");
        Payment payment=new Payment(); payment.setReference(paymentReferences.generate()); payment.setInvoice(invoice); payment.setRecordedBy(actor);
        payment.setMethod(request.method()); payment.setAmount(amount); payment.setExternalReference(trim(request.externalReference()));
        payment.setIdempotencyKey(request.idempotencyKey()); payment.setStatus(PaymentStatus.RECORDED);
        payments.saveAndFlush(payment);
        invoice.setPaidAmount(money(invoice.getPaidAmount().add(amount))); invoice.setBalanceAmount(money(invoice.getTotalAmount().subtract(invoice.getPaidAmount())));
        invoice.setStatus(invoice.getBalanceAmount().compareTo(ZERO)==0 ? InvoiceStatus.PAID : InvoiceStatus.PARTIALLY_PAID);
        Invoice saved=invoices.saveAndFlush(invoice); audit(saved,actor,BillingAction.PAYMENT_RECORDED,"Payment "+payment.getReference(),null,snapshot(saved));
        return paymentResponse(payment);
    }

    @Transactional
    public RefundResponse recordRefund(Long paymentId, RefundRequest request, Long actorId) {
        User actor=users.findByIdForUpdate(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
        if(actor.getRole()!=role.ADMIN) throw new org.springframework.security.access.AccessDeniedException("Only administrators can record refunds");
        Optional<Refund> duplicate=refunds.findByIdempotencyKey(request.idempotencyKey());
        if(duplicate.isPresent()) { Refund existing=duplicate.get(); if(!Objects.equals(existing.getPayment().getId(),paymentId) || existing.getAmount().compareTo(request.amount())!=0 || !Objects.equals(existing.getReason(),request.reason().trim()) || !Objects.equals(existing.getExternalReference(),trim(request.externalReference()))) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Idempotency key already used for another refund"); return refundResponse(existing); }
        Payment payment=payments.findByIdForUpdate(paymentId).orElseThrow(() -> new com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound("Payment not found"));
        BigDecimal amount=money(request.amount());
        if(payment.getVersion()!=request.version()) throw new jakarta.persistence.OptimisticLockException("Payment version conflict");
        BigDecimal available=money(payment.getAmount().subtract(payment.getRefundedAmount()));
        if(amount.compareTo(available)>0) throw new IllegalArgumentException("Refund exceeds refundable payment amount");
        Invoice invoice=lockInvoice(payment.getInvoice().getId());
        Refund refund=new Refund(); refund.setReference(refundReferences.generate()); refund.setPayment(payment); refund.setRecordedBy(actor);
        refund.setAmount(amount); refund.setReason(request.reason().trim()); refund.setExternalReference(trim(request.externalReference()));
        refund.setIdempotencyKey(request.idempotencyKey()); refund.setStatus(RefundStatus.RECORDED); refunds.save(refund);
        payment.setRefundedAmount(money(payment.getRefundedAmount().add(amount)));
        payment.setStatus(payment.getRefundedAmount().compareTo(payment.getAmount())==0 ? PaymentStatus.REFUNDED : PaymentStatus.PARTIALLY_REFUNDED);
        payments.saveAndFlush(payment);
        invoice.setRefundedAmount(money(invoice.getRefundedAmount().add(amount)));
        invoice.setPaidAmount(money(invoice.getPaidAmount().subtract(amount)));
        invoice.setBalanceAmount(money(invoice.getTotalAmount().subtract(invoice.getPaidAmount())));
        invoice.setStatus(invoice.getBalanceAmount().compareTo(ZERO)==0 ? InvoiceStatus.PAID : (invoice.getPaidAmount().compareTo(ZERO)>0 ? InvoiceStatus.PARTIALLY_PAID : InvoiceStatus.UNPAID));
        Invoice saved=invoices.saveAndFlush(invoice); audit(saved,actor,BillingAction.REFUND_RECORDED,refund.getReason(),null,snapshot(saved,refund.getReference()));
        return refundResponse(refund);
    }

    @Transactional
    public InvoiceResponse cancelInvoice(Long invoiceId, InvoiceCancelRequest request, Long actorId) {
        User actor=users.findByIdForUpdate(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
        if(actor.getRole()!=role.ADMIN) throw new org.springframework.security.access.AccessDeniedException("Only administrators can cancel invoices");
        Invoice invoice=lockInvoice(invoiceId);
        if(invoice.getVersion()!=request.version()) throw new jakarta.persistence.OptimisticLockException("Invoice version conflict");
        if(invoice.getPaidAmount().compareTo(ZERO)>0 || invoice.getRefundedAmount().compareTo(ZERO)>0) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Invoices with payment activity cannot be cancelled; record refunds instead");
        if(invoice.getStatus()==InvoiceStatus.CANCELLED) throw new com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException("Invoice is already cancelled");
        String before=snapshot(invoice); invoice.setStatus(InvoiceStatus.CANCELLED); invoice.setCancelledAt(now()); invoice.setCancellationReason(request.reason().trim());
        Invoice saved=invoices.saveAndFlush(invoice); audit(saved,actor,BillingAction.CANCELLED,request.reason(),before,snapshot(saved)); return response(saved);
    }

    @Transactional(readOnly=true)
    public InvoiceResponse getInvoice(Long invoiceId, Long actorId) {
        Invoice invoice=invoices.findById(invoiceId).orElseThrow(() -> new com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound("Invoice not found"));
        authorizeInvoiceRead(invoice,actorId); return response(invoice);
    }

    @Transactional(readOnly=true)
    public Page<InvoiceResponse> getPatientInvoices(Long patientId, Long actorId, Pageable pageable) {
        User actor=users.findById(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
        if(actor.getRole()!=role.ADMIN && actor.getRole()!=role.RECEPTIONIST && !(actor.getRole()==role.PATIENT && patients.findByUser_Id(actor.getId()).map(p -> Objects.equals(p.getId(),patientId)).orElse(false))) throw new org.springframework.security.access.AccessDeniedException("Access denied");
        return invoices.findByAppointment_Patient_IdAndStatusNotIn(patientId,List.of(InvoiceStatus.DRAFT),pageable).map(this::response);
    }

    @Transactional(readOnly=true)
    public Page<BillingHistoryResponse> getHistory(Long invoiceId, Long actorId, Pageable pageable) {
        Invoice invoice=invoices.findById(invoiceId).orElseThrow(() -> new com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound("Invoice not found"));
        User actor=users.findById(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
        if(actor.getRole()!=role.ADMIN && actor.getRole()!=role.RECEPTIONIST) throw new org.springframework.security.access.AccessDeniedException("Access denied");
        return history.findByInvoice_IdOrderByCreatedAtAscIdAsc(invoiceId,pageable).map(h -> new BillingHistoryResponse(h.getId(),h.getActor().getId(),h.getAction(),h.getReason(),h.getPreviousSnapshot(),h.getNewSnapshot(),h.getCreatedAt()));
    }

    @Transactional(readOnly=true)
    public BillingStatisticsResponse statistics(LocalDate from, LocalDate to, Long actorId) {
        User actor=users.findById(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
        if(actor.getRole()!=role.ADMIN) throw new org.springframework.security.access.AccessDeniedException("Only administrators can view billing statistics");
        if(from==null || to==null || to.isBefore(from) || ChronoUnit.DAYS.between(from,to)>366) throw new IllegalArgumentException("Invalid date range");
        LocalDateTime start=from.atStartOfDay(), end=to.plusDays(1).atStartOfDay();
        BigDecimal gross=nvl(payments.sumRecorded(start,end)), refunded=nvl(refunds.sumRecorded(start,end));
        BigDecimal outstanding=nvl(invoices.sumOutstanding(List.of(InvoiceStatus.UNPAID,InvoiceStatus.PARTIALLY_PAID)));
        long count=invoices.countByIssuedAtGreaterThanEqualAndIssuedAtLessThan(start,end);
        return new BillingStatisticsResponse(from,to,money(gross),money(refunded),money(gross.subtract(refunded)),money(outstanding),count);
    }

    @Transactional(readOnly=true)
    public Page<InvoiceResponse> listInvoices(InvoiceStatus status, Long actorId, Pageable pageable) {
        User actor=users.findById(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found"));
        if(actor.getRole()==role.PATIENT) {
            Long patientId=patients.findByUser_Id(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("Patient profile required")).getId();
            if(status==InvoiceStatus.DRAFT) return Page.empty(pageable);
            if(status!=null) return invoices.findByAppointment_Patient_IdAndStatus(patientId,status,pageable).map(this::response);
            return getPatientInvoices(patientId,actorId,pageable);
        }
        if(actor.getRole()!=role.ADMIN && actor.getRole()!=role.RECEPTIONIST) throw new org.springframework.security.access.AccessDeniedException("Access denied");
        return (status==null?invoices.findAll(pageable):invoices.findByStatus(status,pageable)).map(this::response);
    }
    @Transactional(readOnly=true)
    public Page<PaymentResponse> listPayments(Long invoiceId,Long actorId,Pageable pageable) {
        getInvoice(invoiceId,actorId);
        return payments.findByInvoice_Id(invoiceId,pageable).map(this::paymentResponse);
    }
    @Transactional(readOnly=true)
    public PaymentResponse getPayment(Long id,Long actorId) {
        Payment payment=payments.findById(id).orElseThrow(() -> new com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound("Payment not found"));
        authorizeInvoiceRead(payment.getInvoice(),actorId);
        return paymentResponse(payment);
    }
    private void addRequestedItems(Invoice invoice,List<InvoiceItemRequest> requests) {
        for(InvoiceItemRequest request:requests) {
            InvoiceItem item=new InvoiceItem(); item.setInvoice(invoice); item.setType(InvoiceItemType.SERVICE);
            item.setDescription(request.description().trim()); item.setQuantity(request.quantity()); item.setUnitPrice(money(request.unitPrice()));
            item.setAmount(money(item.getUnitPrice().multiply(BigDecimal.valueOf(item.getQuantity())))); validateInvoiceAmount(item.getAmount()); invoice.getItems().add(item);
        }
    }
    private void recalculate(Invoice invoice,BigDecimal discount,BigDecimal taxRate) {
        BigDecimal subtotal=invoice.getItems().stream().map(InvoiceItem::getAmount).reduce(ZERO,BigDecimal::add);
        BigDecimal discountAmount=money(discount);
        if(discountAmount.compareTo(subtotal)>0) throw new IllegalArgumentException("Discount cannot exceed subtotal");
        BigDecimal taxable=subtotal.subtract(discountAmount); BigDecimal tax=money(taxable.multiply(taxRate).divide(new BigDecimal("100"),2,RoundingMode.HALF_UP));
        validateInvoiceAmount(subtotal); validateInvoiceAmount(tax); validateInvoiceAmount(taxable.add(tax));
        invoice.setSubtotal(money(subtotal)); invoice.setDiscountAmount(discountAmount); invoice.setTaxRate(taxRate);
        invoice.setTaxAmount(tax); invoice.setTotalAmount(money(taxable.add(tax))); invoice.setPaidAmount(ZERO);
        invoice.setRefundedAmount(ZERO); invoice.setBalanceAmount(invoice.getTotalAmount());
    }
    private User requireStaff(Long id) { User u=users.findByIdForUpdate(id).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found")); if(u.getRole()!=role.ADMIN && u.getRole()!=role.RECEPTIONIST) throw new org.springframework.security.access.AccessDeniedException("Billing staff access required"); return u; }
    private Invoice lockInvoice(Long id) { return invoices.findByIdForUpdate(id).orElseThrow(() -> new com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound("Invoice not found")); }
    private void authorizeInvoiceRead(Invoice invoice,Long actorId) { User u=users.findById(actorId).orElseThrow(() -> new org.springframework.security.access.AccessDeniedException("User not found")); if(u.getRole()==role.ADMIN || u.getRole()==role.RECEPTIONIST) return; if(u.getRole()==role.PATIENT && invoice.getStatus()!=InvoiceStatus.DRAFT && patients.findByUser_Id(u.getId()).map(p -> Objects.equals(p.getId(),invoice.getAppointment().getPatient().getId())).orElse(false)) return; throw new org.springframework.security.access.AccessDeniedException("Access denied"); }
    private void audit(Invoice invoice,User actor,BillingAction action,String reason,String previous,String current) { BillingHistory h=new BillingHistory(); h.setInvoice(invoice); h.setActor(actor); h.setAction(action); h.setReason(reason); h.setPreviousSnapshot(previous); h.setNewSnapshot(current); history.save(h); }
    private String snapshot(Invoice i) { return snapshot(i,null); }
    private String snapshot(Invoice i,String refundReference) { try { Map<String,Object> values=new java.util.HashMap<>(Map.of("reference",i.getReference(),"status",i.getStatus().name(),"subtotal",i.getSubtotal(),"discount",i.getDiscountAmount(),"tax",i.getTaxAmount(),"total",i.getTotalAmount(),"paid",i.getPaidAmount(),"refunded",i.getRefundedAmount(),"balance",i.getBalanceAmount())); if(refundReference!=null) values.put("refundReference",refundReference); return mapper.writeValueAsString(values); } catch(JacksonException e) { throw new IllegalStateException("Could not create billing audit snapshot",e); } }
    private InvoiceResponse response(Invoice i) { List<InvoiceItemResponse> lines=i.getItems().stream().map(x -> new InvoiceItemResponse(x.getId(),x.getType(),x.getDescription(),x.getQuantity(),x.getUnitPrice(),x.getAmount())).toList(); return new InvoiceResponse(i.getId(),i.getReference(),i.getAppointment().getId(),i.getAppointment().getPatient().getId(),i.getStatus(),i.getSubtotal(),i.getDiscountAmount(),i.getTaxRate(),i.getTaxAmount(),i.getTotalAmount(),i.getPaidAmount(),i.getRefundedAmount(),i.getBalanceAmount(),i.getCurrency(),lines,i.getIssuedAt(),i.getCancelledAt(),i.getCancellationReason(),i.getCreatedAt(),i.getUpdatedAt(),i.getVersion()); }
    private PaymentResponse paymentResponse(Payment p) { return new PaymentResponse(p.getId(),p.getReference(),p.getInvoice().getId(),p.getMethod(),p.getStatus(),p.getAmount(),p.getRefundedAmount(),p.getExternalReference(),p.getCreatedAt(),p.getVersion()); }
    private RefundResponse refundResponse(Refund r) { return new RefundResponse(r.getId(),r.getReference(),r.getPayment().getId(),r.getAmount(),r.getStatus(),r.getReason(),r.getExternalReference(),r.getCreatedAt()); }
    private void validateInvoiceAmount(BigDecimal amount) { if(amount.abs().compareTo(new BigDecimal("999999999999.99"))>0) throw new IllegalArgumentException("Invoice amount exceeds supported precision"); }
    private BigDecimal money(BigDecimal value) { return value.setScale(2,RoundingMode.HALF_UP); }
    private BigDecimal nvl(BigDecimal value) { return value==null?ZERO:value; }
    private String trim(String value) { return value==null || value.isBlank()?null:value.trim(); }
    private LocalDateTime now() { return LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
}
