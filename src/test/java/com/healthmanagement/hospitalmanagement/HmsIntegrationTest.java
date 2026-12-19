package com.healthmanagement.hospitalmanagement;

import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.security.*;
import com.healthmanagement.hospitalmanagement.service.*;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import java.net.URI;
import java.net.http.*;
import java.time.*;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment=SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class HmsIntegrationTest {
    @DynamicPropertySource
    static void database(DynamicPropertyRegistry r) {
        String url=System.getenv("HMS_TEST_DB_URL");
        if(url==null || !url.matches("jdbc:mysql://localhost:3306/hms_quality_test")) throw new IllegalStateException("Dedicated hms_quality_test database required");
        r.add("spring.datasource.url",()->url);
        r.add("spring.datasource.username",()->System.getenv("HMS_TEST_DB_USER"));
        r.add("spring.datasource.password",()->System.getenv("HMS_TEST_DB_PASSWORD"));
        r.add("spring.jpa.hibernate.ddl-auto",()->"create-drop");
        r.add("admin.bootstrap.enabled",()->"false");
        r.add("jwt.secret",()->Base64.getEncoder().encodeToString(new byte[32]));
        r.add("jwt.expiration",()->3600000);
        r.add("spring.mail.port",()->1);
    }
    @LocalServerPort int port;
    @Autowired UserRepository users;
    @Autowired DoctorRepository doctors;
    @Autowired PatientRepository patients;
    @Autowired DoctorScheduleRepository schedules;
    @Autowired AppointmentRepository appointments;
    @Autowired AppointmentService booking;
    @Autowired BillingService billing;
    @Autowired JwtService jwt;
    @Autowired CustomUserDetailsService details;
    User admin, receptionist, doctorUser, patientUser, secondAdmin;
    Doctor doctor;
    Patient patient;
    LocalDate date=LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(2);
    User user(role role,int n) {
        User u=new User(); u.setFirstname("Test"); u.setLastname("Account"); u.setEmail("quality"+n+"@example.test"); u.setMobile("900000000"+n); u.setPassword("unused-test-password"); u.setRole(role); u.setStatus(userstatus.ACTIVE); u.setEmailverified(true); return users.saveAndFlush(u);
    }
    @BeforeAll void seed() {
        admin=user(role.ADMIN,1); receptionist=user(role.RECEPTIONIST,2); doctorUser=user(role.DOCTOR,3); patientUser=user(role.PATIENT,4); secondAdmin=user(role.ADMIN,5);
        doctor=new Doctor(); doctor.setDoctorcode("QA-D"); doctor.setFirstname("Test"); doctor.setLastname("Doctor"); doctor.setGender(gender.male); doctor.setEmail(doctorUser.getEmail()); doctor.setMobile(doctorUser.getMobile()); doctor.setSpecialization("General"); doctor.setQualification("Test"); doctor.setExperience(5); doctor.setRegistrationnumber("QA-REG"); doctor.setConsultationfee(new BigDecimal("100.00")); doctor.setJoiningdate(date.minusYears(1)); doctor.setDoctorstatus(doctorstatus.ACTIVE); doctor.setUser(doctorUser); doctor=doctors.saveAndFlush(doctor);
        patient=new Patient(); patient.setPatientcode("QA-P"); patient.setFirstname("Test"); patient.setLastname("Patient"); patient.setAge("25"); patient.setGender(gender.male); patient.setEmail(patientUser.getEmail()); patient.setMobile(9000000004L); patient.setAadhar(100000000004L); patient.setBloodgroup(bloodgroup.O_POSITIVE); patient.setAddress("Synthetic"); patient.setEmergencycontact("9000000009"); patient.setAdmitdate(date.toString()); patient.setStatus(patientstatus.ACTIVE); patient.setUser(patientUser); patient=patients.saveAndFlush(patient);
        DoctorSchedule shift=new DoctorSchedule(); shift.setDoctor(doctor); shift.setDayOfWeek(date.getDayOfWeek()); shift.setStartTime(LocalTime.of(10,0)); shift.setEndTime(LocalTime.of(12,0)); shift.setConsultationMinutes(30); schedules.saveAndFlush(shift);
    }
    int get(String path,User u) throws Exception {
        var req=HttpRequest.newBuilder(URI.create("http://localhost:"+port+path)).GET();
        if(u!=null) req.header("Authorization","Bearer "+jwt.generateToken(details.loadUserByUsername(u.getEmail())));
        return HttpClient.newHttpClient().send(req.build(),HttpResponse.BodyHandlers.discarding()).statusCode();
    }
    @Test void anonymousDenied() throws Exception { assertEquals(401,get("/user/me",null)); }
    @Test void adminAllowed() throws Exception { assertEquals(200,get("/user/me",admin)); }
    @Test void patientDeniedAdmin() throws Exception { assertEquals(403,get("/user/all",patientUser)); }
    @Test void doctorDeniedBilling() throws Exception { assertEquals(403,get("/billing/invoices",doctorUser)); }
    @Test void receptionistDeniedClinical() throws Exception { assertEquals(403,get("/medical-records",receptionist)); }
    @Test void patientDirectoryAllowed() throws Exception { assertEquals(200,get("/doctor/directory",patientUser)); }
    boolean attempt(User u,Runnable work) {
        var principal=details.loadUserByUsername(u.getEmail());
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(principal,null,principal.getAuthorities()));
        try { work.run(); return true; } catch(BusinessRuleException | jakarta.persistence.OptimisticLockException | org.springframework.dao.OptimisticLockingFailureException e) { return false; } finally { SecurityContextHolder.clearContext(); }
    }
    void race(Callable<Boolean> a,Callable<Boolean> b) throws Exception {
        ExecutorService pool=Executors.newFixedThreadPool(2); CountDownLatch ready=new CountDownLatch(2),start=new CountDownLatch(1);
        try { var x=pool.submit(()->{ready.countDown(); if(!start.await(10,TimeUnit.SECONDS)) throw new IllegalStateException("Start timeout"); return a.call();}); var y=pool.submit(()->{ready.countDown(); if(!start.await(10,TimeUnit.SECONDS)) throw new IllegalStateException("Start timeout"); return b.call();}); assertTrue(ready.await(10,TimeUnit.SECONDS)); start.countDown(); assertNotEquals(x.get(30,TimeUnit.SECONDS),y.get(30,TimeUnit.SECONDS)); } finally { pool.shutdownNow(); }
    }
    @Test void concurrentBooking() throws Exception {
        var req=new AppointmentBookingRequest(patient.getId(),doctor.getId(),date,LocalTime.of(10,0),"Quality test");
        race(()->attempt(admin,()->booking.book(req)),()->attempt(receptionist,()->booking.book(req)));
        assertEquals(1,appointments.findAll().stream().filter(a->a.getAppointmentDate().equals(date)&&a.getStartTime().equals(LocalTime.of(10,0))).count());
    }
    InvoiceResponse invoice() {
        Appointment a=new Appointment(); a.setReference("QA-"+UUID.randomUUID()); a.setDoctor(doctor); a.setPatient(patient); a.setAppointmentDate(date.minusDays(1)); a.setStartTime(LocalTime.NOON); a.setEndTime(LocalTime.of(12,30)); a.setStatus(AppointmentStatus.COMPLETED); a.setConsultationFee(new BigDecimal("100.00")); a=appointments.saveAndFlush(a);
        var draft=billing.createInvoice(new InvoiceCreateRequest(a.getId(),List.of(),BigDecimal.ZERO,BigDecimal.ZERO),admin.getId());
        return billing.issueInvoice(draft.id(),draft.version(),admin.getId());
    }
    @Test void concurrentPayments() throws Exception {
        var i=invoice(); var amount=new BigDecimal("100.00");
        race(()->attempt(admin,()->billing.recordPayment(i.id(),new PaymentRequest(amount,PaymentMethod.CASH,null,"pay-a",i.version()),admin.getId())),()->attempt(receptionist,()->billing.recordPayment(i.id(),new PaymentRequest(amount,PaymentMethod.CASH,null,"pay-b",i.version()),receptionist.getId())));
        var result=billing.getInvoice(i.id(),admin.getId()); assertEquals(0,amount.compareTo(result.paidAmount())); assertEquals(0,BigDecimal.ZERO.compareTo(result.balanceAmount()));
    }
    @Test void concurrentRefunds() throws Exception {
        var i=invoice(); var amount=new BigDecimal("100.00"); var pay=billing.recordPayment(i.id(),new PaymentRequest(amount,PaymentMethod.CASH,null,"refund-seed",i.version()),admin.getId());
        race(()->attempt(admin,()->billing.recordRefund(pay.id(),new RefundRequest(amount,"Test",null,"refund-a",pay.version()),admin.getId())),()->attempt(secondAdmin,()->billing.recordRefund(pay.id(),new RefundRequest(amount,"Test",null,"refund-b",pay.version()),secondAdmin.getId())));
        var result=billing.getInvoice(i.id(),admin.getId()); assertEquals(0,amount.compareTo(result.refundedAmount())); assertEquals(0,BigDecimal.ZERO.compareTo(result.paidAmount()));
    }
    @Test void maximumRefundReasonPreserved() {
        var i=invoice(); var amount=new BigDecimal("100.00");
        var pay=billing.recordPayment(i.id(),new PaymentRequest(amount,PaymentMethod.CASH,null,"long-reason-payment",i.version()),admin.getId());
        String reason="R".repeat(500);
        var refund=billing.recordRefund(pay.id(),new RefundRequest(amount,reason,null,"long-reason-refund",pay.version()),admin.getId());
        assertEquals(reason,refund.reason());
        var entries=billing.getHistory(i.id(),admin.getId(),org.springframework.data.domain.PageRequest.of(0,20));
        var entry=entries.getContent().stream().filter(h->h.action()==BillingAction.REFUND_RECORDED).findFirst().orElseThrow();
        assertEquals(reason,entry.reason());
        assertTrue(entry.newSnapshot().contains(refund.reference()));
    }
}
