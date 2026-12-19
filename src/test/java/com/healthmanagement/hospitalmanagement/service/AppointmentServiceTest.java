package com.healthmanagement.hospitalmanagement.service;
import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import org.junit.jupiter.api.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import java.util.*;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
import static org.mockito.ArgumentMatchers.*;
class AppointmentServiceTest {
    AppointmentRepository repo=mock(AppointmentRepository.class);
    DoctorRepository doctors=mock(DoctorRepository.class);
    PatientRepository patients=mock(PatientRepository.class);
    UserRepository users=mock(UserRepository.class);
    DoctorAvailabilityService availability=mock(DoctorAvailabilityService.class);
    AppointmentService service=new AppointmentService(repo,mock(jakarta.persistence.EntityManager.class),mock(AppointmentHistoryRepository.class),doctors,patients,users,availability,mock(AppointmentReferenceGenerator.class),mock(AppointmentNotificationService.class));
    User actor=new User();
    LocalDate date=LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(1);
    LocalTime start=LocalTime.of(10,0),end=start.plusMinutes(30);
    AppointmentBookingRequest request=new AppointmentBookingRequest(1L,2L,date,start,"Test");
    @BeforeEach void setup(){
        actor.setId(3L); actor.setRole(role.ADMIN);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("test@example.com",null,List.of()));
        when(users.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(actor));
    }
    @AfterEach void cleanup(){SecurityContextHolder.clearContext();}
    void slotSetup(){
        Doctor d=new Doctor(); d.setId(2L);
        Patient p=new Patient(); p.setId(1L); p.setStatus(patientstatus.ACTIVE);
        when(doctors.findByIdForUpdate(2L)).thenReturn(Optional.of(d));
        when(patients.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        when(availability.getAvailability(2L,date)).thenReturn(new DoctorAvailabilityResponse(2L,date,null,List.of(new DoctorAvailabilityResponse.Slot(1L,start,end))));
    }
    @Test void doctorConflictRejected(){
        slotSetup(); when(repo.findDoctorConflicts(eq(2L),eq(date),eq(start),eq(end),anyCollection())).thenReturn(List.of(new Appointment()));
        assertThrows(BusinessRuleException.class,()->service.book(request)); verify(repo,never()).saveAndFlush(any());
    }
    @Test void patientConflictRejected(){
        slotSetup(); when(repo.findPatientConflicts(eq(1L),eq(date),eq(start),eq(end),anyCollection())).thenReturn(List.of(new Appointment()));
        assertThrows(BusinessRuleException.class,()->service.book(request)); verify(repo,never()).saveAndFlush(any());
    }
    @Test void unavailableSlotRejected(){
        slotSetup(); when(availability.getAvailability(2L,date)).thenReturn(new DoctorAvailabilityResponse(2L,date,null,List.of()));
        assertThrows(BusinessRuleException.class,()->service.book(request)); verify(repo,never()).saveAndFlush(any());
    }
    @Test void patientCannotBookForAnotherPatient(){
        actor.setRole(role.PATIENT); Patient p=new Patient(); p.setId(9L);
        when(patients.findByUser_Id(3L)).thenReturn(Optional.of(p));
        assertThrows(AccessDeniedException.class,()->service.book(request)); verifyNoInteractions(doctors,repo);
    }
}
