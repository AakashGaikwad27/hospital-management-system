package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.MedicalRecordRepository;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.lowagie.text.pdf.PdfReader;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import java.math.BigDecimal;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PdfRenderingTest {
    private final BillingService billing = mock(BillingService.class);
    private final PrescriptionService prescriptions = mock(PrescriptionService.class);
    private final MedicalRecordRepository records = mock(MedicalRecordRepository.class);
    private final LocalDateTime now = LocalDateTime.of(2026,12,19,10,0);
    private final BigDecimal amount = new BigDecimal("100.00");
    private final BigDecimal zero = new BigDecimal("0.00");

    private void configure(Object service) {
        ReflectionTestUtils.setField(service,"hospitalName","Test Hospital");
        ReflectionTestUtils.setField(service,"fontPath",System.getProperty("hms.test.pdf.font","C:/Windows/Fonts/arial.ttf"));
    }
    private InvoiceResponse invoice(InvoiceStatus status) {
        return new InvoiceResponse(1L,"INV-TEST",2L,3L,status,amount,zero,zero,zero,amount,zero,zero,amount,"INR",List.of(),now,null,null,now,now,0L);
    }
    private void checkPdf(byte[] bytes) throws Exception {
        assertTrue(bytes.length > 100);
        PdfReader reader = new PdfReader(bytes);
        try { assertTrue(reader.getNumberOfPages() >= 1); } finally { reader.close(); }
    }
    @Test void invoiceRenders() throws Exception {
        var service = new BillingPdfService(billing); configure(service);
        when(billing.getInvoice(1L,9L)).thenReturn(invoice(InvoiceStatus.UNPAID));
        checkPdf(service.invoice(1L,9L));
    }
    @Test void draftInvoiceRejected() {
        var service = new BillingPdfService(billing); configure(service);
        when(billing.getInvoice(1L,9L)).thenReturn(invoice(InvoiceStatus.DRAFT));
        assertThrows(BusinessRuleException.class,()->service.invoice(1L,9L));
    }
    @Test void receiptRenders() throws Exception {
        var service = new BillingPdfService(billing); configure(service);
        when(billing.getPayment(4L,9L)).thenReturn(new PaymentResponse(4L,"PAY-TEST",1L,PaymentMethod.CASH,PaymentStatus.RECORDED,amount,zero,null,now,0L));
        when(billing.getInvoice(1L,9L)).thenReturn(invoice(InvoiceStatus.PAID));
        checkPdf(service.receipt(4L,9L));
    }
    private PrescriptionResponse rx(PrescriptionStatus status) {
        return new PrescriptionResponse(1L,"RX-TEST",2L,3L,4L,status,"Test instructions",List.of(new PrescriptionItemResponse(1L,1L,"Test medicine","Test generic","10 mg",MedicineForm.TABLET,"1 tablet","Daily","Oral",3,"Test only")),now,now,now,null,null,0L);
    }
    @Test void prescriptionRenders() throws Exception {
        var service = new PrescriptionPdfService(prescriptions,records); configure(service);
        var doctor = new Doctor(); doctor.setFirstname("Demo"); doctor.setLastname("Doctor"); doctor.setSpecialization("General");
        var patient = new Patient(); patient.setFirstname("Demo"); patient.setLastname("Patient"); patient.setPatientcode("TEST001");
        var appointment = new Appointment(); appointment.setDoctor(doctor); appointment.setPatient(patient); appointment.setAppointmentDate(now.toLocalDate());
        var record = new MedicalRecord(); record.setAppointment(appointment);
        when(prescriptions.get(1L)).thenReturn(rx(PrescriptionStatus.ISSUED));
        when(records.findById(2L)).thenReturn(Optional.of(record));
        checkPdf(service.generate(1L));
    }
    @Test void draftPrescriptionRejected() {
        var service = new PrescriptionPdfService(prescriptions,records); configure(service);
        when(prescriptions.get(1L)).thenReturn(rx(PrescriptionStatus.DRAFT));
        assertThrows(BusinessRuleException.class,()->service.generate(1L));
        verifyNoInteractions(records);
    }
}
