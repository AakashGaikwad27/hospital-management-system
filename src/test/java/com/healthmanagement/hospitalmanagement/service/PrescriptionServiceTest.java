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
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class PrescriptionServiceTest {
    UserRepository users=mock(UserRepository.class);
    DoctorRepository doctors=mock(DoctorRepository.class);
    PatientRepository patients=mock(PatientRepository.class);
    MedicalRecordRepository records=mock(MedicalRecordRepository.class);
    User user=new User(); Doctor doctor=new Doctor(); Patient patient=new Patient();
    Appointment appointment=new Appointment(); MedicalRecord record=new MedicalRecord();
    @BeforeEach void setup(){
        user.setId(1L); user.setRole(role.DOCTOR); doctor.setId(2L); patient.setId(3L);
        appointment.setId(4L); appointment.setDoctor(doctor); appointment.setPatient(patient);
        record.setId(5L); record.setAppointment(appointment);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken("test@example.com",null,List.of()));
        when(users.findByEmailIgnoreCase("test@example.com")).thenReturn(Optional.of(user));
        when(doctors.findByUser_Id(1L)).thenReturn(Optional.of(doctor));
    }
    @AfterEach void clear(){SecurityContextHolder.clearContext();}
    PrescriptionRepository prescriptions=mock(PrescriptionRepository.class);
    MedicineRepository medicines=mock(MedicineRepository.class);
    PrescriptionService service=new PrescriptionService(prescriptions,mock(PrescriptionHistoryRepository.class),records,medicines,users,doctors,patients,mock(PrescriptionReferenceGenerator.class));
    PrescriptionCreateRequest request=new PrescriptionCreateRequest(5L,null,List.of(new PrescriptionItemRequest(7L,"test","test","test",1,null)));
    @Test void draftMedicalRecordRejected(){
        record.setStatus(MedicalRecordStatus.DRAFT); when(records.findByIdForUpdate(5L)).thenReturn(Optional.of(record));
        assertThrows(BusinessRuleException.class,()->service.create(request));
    }
    @Test void inactiveMedicineRejected(){
        record.setStatus(MedicalRecordStatus.FINALIZED); when(records.findByIdForUpdate(5L)).thenReturn(Optional.of(record));
        Medicine m=new Medicine(); m.setId(7L); m.setActive(false);
        when(medicines.findByIdForUpdate(7L)).thenReturn(Optional.of(m));
        assertThrows(BusinessRuleException.class,()->service.create(request));
        verify(prescriptions,never()).saveAndFlush(any());
    }
    @Test void duplicateActivePrescriptionRejected(){
        record.setStatus(MedicalRecordStatus.FINALIZED); when(records.findByIdForUpdate(5L)).thenReturn(Optional.of(record));
        when(prescriptions.existsByMedicalRecord_IdAndStatusIn(eq(5L),any())).thenReturn(true);
        assertThrows(BusinessRuleException.class,()->service.create(request));
    }
    @Test void staleIssueRejected(){
        Prescription p=new Prescription(); p.setMedicalRecord(record); p.setVersion(2L);
        when(prescriptions.findByIdForUpdate(8L)).thenReturn(Optional.of(p));
        assertThrows(BusinessRuleException.class,()->service.issue(8L,1L));
    }
    @Test void patientDraftDenied(){
        user.setRole(role.PATIENT); Prescription p=new Prescription(); p.setMedicalRecord(record); p.setStatus(PrescriptionStatus.DRAFT);
        when(prescriptions.findById(8L)).thenReturn(Optional.of(p));
        assertThrows(AccessDeniedException.class,()->service.get(8L));
    }
}
