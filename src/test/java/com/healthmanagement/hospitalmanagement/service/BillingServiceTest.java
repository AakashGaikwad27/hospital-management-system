package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import org.junit.jupiter.api.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.data.domain.*;
import jakarta.persistence.OptimisticLockException;
import tools.jackson.databind.ObjectMapper;
import java.math.BigDecimal;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;

class BillingServiceTest {
    InvoiceRepository invoices;
    PaymentRepository payments;
    RefundRepository refunds;
    AppointmentRepository appointments;
    UserRepository users;
    PatientRepository patients;
    BillingService service;
    Invoice invoice;
    Appointment appointment;
    User admin;
    Patient patient;

    static BigDecimal money(String value) { return new BigDecimal(value); }

    @BeforeEach void setup() {
        invoices=mock(InvoiceRepository.class);
        payments=mock(PaymentRepository.class);
        refunds=mock(RefundRepository.class);
        appointments=mock(AppointmentRepository.class);
        users=mock(UserRepository.class);
        patients=mock(PatientRepository.class);
        InvoiceReferenceGenerator ir=mock(InvoiceReferenceGenerator.class);
        PaymentReferenceGenerator pr=mock(PaymentReferenceGenerator.class);
        RefundReferenceGenerator rr=mock(RefundReferenceGenerator.class);
        when(ir.generate()).thenReturn("INV-TEST");
        when(pr.generate()).thenReturn("PAY-TEST");
        when(rr.generate()).thenReturn("REF-TEST");
        ObjectMapper mapper=mock(ObjectMapper.class);
        when(mapper.writeValueAsString(any())).thenReturn("{}");
        service=new BillingService(invoices,mock(InvoiceItemRepository.class),payments,refunds,mock(BillingHistoryRepository.class),appointments,users,patients,ir,pr,rr,mapper);
        admin=new User(); admin.setId(1L); admin.setRole(role.ADMIN);
        patient=new Patient(); patient.setId(7L);
        appointment=new Appointment(); appointment.setId(2L); appointment.setReference("APT-TEST"); appointment.setPatient(patient); appointment.setStatus(AppointmentStatus.COMPLETED); appointment.setConsultationFee(money("1000.00"));
        invoice=new Invoice(); invoice.setId(3L); invoice.setReference("INV-TEST"); invoice.setAppointment(appointment); invoice.setStatus(InvoiceStatus.UNPAID); invoice.setTotalAmount(money("1000.00")); invoice.setBalanceAmount(money("1000.00"));
        when(users.findByIdForUpdate(1L)).thenReturn(Optional.of(admin));
        when(users.findById(1L)).thenReturn(Optional.of(admin));
        when(appointments.findByIdForUpdate(2L)).thenReturn(Optional.of(appointment));
        when(invoices.findByIdForUpdate(3L)).thenReturn(Optional.of(invoice));
        when(invoices.findById(3L)).thenReturn(Optional.of(invoice));
        when(invoices.saveAndFlush(any(Invoice.class))).thenAnswer(i -> i.getArgument(0));
    }
    PaymentRequest payment(String amount) { return new PaymentRequest(money(amount),PaymentMethod.CASH,null,"key-1",0L); }
    RefundRequest refund(String amount) { return new RefundRequest(money(amount),"Test refund",null,"refund-1",0L); }
    void patientActor(Long profileId) {
        User u=new User(); u.setId(4L); u.setRole(role.PATIENT);
        Patient p=new Patient(); p.setId(profileId);
        when(users.findById(4L)).thenReturn(Optional.of(u));
        when(patients.findByUser_Id(4L)).thenReturn(Optional.of(p));
    }
    @Test void calculatesDiscountAndTax() {
        InvoiceResponse result=service.createInvoice(new InvoiceCreateRequest(2L,List.of(new InvoiceItemRequest("Lab",2,money("125.25"))),money("50.00"),money("18.00")),1L);
        assertEquals(money("1250.50"),result.subtotal());
        assertEquals(money("216.09"),result.taxAmount());
        assertEquals(money("1416.59"),result.totalAmount());
        assertEquals(InvoiceStatus.DRAFT,result.status());
    }
    @Test void rejectsOverflow() {
        assertThrows(IllegalArgumentException.class,()->service.createInvoice(new InvoiceCreateRequest(2L,List.of(new InvoiceItemRequest("Lab",2,money("999999999999.99"))),money("0.00"),money("0.00")),1L));
        verify(invoices,never()).saveAndFlush(any());
    }
    @Test void rejectsExcessDiscount() {
        assertThrows(IllegalArgumentException.class,()->service.createInvoice(new InvoiceCreateRequest(2L,List.of(),money("1000.01"),money("0.00")),1L));
    }
    @Test void rejectsDuplicateInvoice() {
        when(invoices.existsByAppointment_IdAndStatusNot(2L,InvoiceStatus.CANCELLED)).thenReturn(true);
        assertThrows(BusinessRuleException.class,()->service.createInvoice(new InvoiceCreateRequest(2L,List.of(),money("0.00"),money("0.00")),1L));
    }
    @Test void partialPayment() {
        service.recordPayment(3L,payment("300.00"),1L);
        assertEquals(money("700.00"),invoice.getBalanceAmount());
        assertEquals(InvoiceStatus.PARTIALLY_PAID,invoice.getStatus());
    }
    @Test void fullPayment() {
        service.recordPayment(3L,payment("1000.00"),1L);
        assertEquals(money("0.00"),invoice.getBalanceAmount());
        assertEquals(InvoiceStatus.PAID,invoice.getStatus());
    }
    @Test void overpaymentRejected() {
        assertThrows(IllegalArgumentException.class,()->service.recordPayment(3L,payment("1000.01"),1L));
        verify(payments,never()).saveAndFlush(any());
    }
    @Test void duplicatePaymentReturnsExisting() {
        Payment p=new Payment(); p.setId(9L); p.setInvoice(invoice); p.setAmount(money("300.00")); p.setMethod(PaymentMethod.CASH);
        when(payments.findByIdempotencyKey("key-1")).thenReturn(Optional.of(p));
        assertEquals(9L,service.recordPayment(3L,payment("300.00"),1L).id());
        verify(payments,never()).saveAndFlush(any());
        assertThrows(BusinessRuleException.class,()->service.recordPayment(3L,payment("301.00"),1L));
    }
    @Test void staleVersionRejected() {
        invoice.setVersion(1L);
        assertThrows(OptimisticLockException.class,()->service.recordPayment(3L,payment("300.00"),1L));
    }
    @Test void missingInvoiceRejected() {
        assertThrows(ResourceNotFound.class,()->service.getInvoice(99L,1L));
    }
    @Test void patientCanReadOwnIssuedInvoice() {
        patientActor(7L); assertEquals(3L,service.getInvoice(3L,4L).id());
    }
    @Test void patientCannotReadOtherInvoice() {
        patientActor(8L); assertThrows(AccessDeniedException.class,()->service.getInvoice(3L,4L));
    }
    @Test void patientCannotReadDraft() {
        patientActor(7L); invoice.setStatus(InvoiceStatus.DRAFT);
        assertThrows(AccessDeniedException.class,()->service.getInvoice(3L,4L));
    }
    @Test void patientDraftListEmpty() {
        patientActor(7L); assertTrue(service.listInvoices(InvoiceStatus.DRAFT,4L,PageRequest.of(0,10)).isEmpty());
    }
    @Test void receptionistCannotRefund() {
        admin.setRole(role.RECEPTIONIST);
        assertThrows(AccessDeniedException.class,()->service.recordRefund(9L,refund("100.00"),1L));
    }
    @Test void excessiveRefundRejected() {
        Payment p=new Payment(); p.setId(9L); p.setInvoice(invoice); p.setAmount(money("300.00")); p.setRefundedAmount(money("100.00"));
        when(payments.findByIdForUpdate(9L)).thenReturn(Optional.of(p));
        assertThrows(IllegalArgumentException.class,()->service.recordRefund(9L,refund("200.01"),1L));
        verify(refunds,never()).save(any());
    }
    @Test void staleRefundVersionRejected() {
        Payment p=new Payment(); p.setId(9L); p.setInvoice(invoice); p.setAmount(money("300.00")); p.setVersion(1L);
        invoice.setPaidAmount(money("300.00")); invoice.setBalanceAmount(money("700.00"));
        when(payments.findByIdForUpdate(9L)).thenReturn(Optional.of(p));
        assertThrows(OptimisticLockException.class,()->service.recordRefund(9L,refund("100.00"),1L));
        verify(refunds,never()).save(any());
    }
}
