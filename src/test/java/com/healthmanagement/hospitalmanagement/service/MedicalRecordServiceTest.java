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
class MedicalRecordServiceTest {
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
    MedicalRecordAmendmentRepository amendments=mock(MedicalRecordAmendmentRepository.class);
    MedicalRecordService service=new MedicalRecordService(records,amendments,mock(AppointmentRepository.class),users,doctors,patients,mock(MedicalRecordReferenceGenerator.class));
    @Test void otherDoctorDenied(){
        Doctor other=new Doctor(); other.setId(9L); appointment.setDoctor(other);
        when(records.findById(5L)).thenReturn(Optional.of(record));
        assertThrows(AccessDeniedException.class,()->service.get(5L));
    }
    @Test void patientDraftDenied(){
        user.setRole(role.PATIENT); record.setStatus(MedicalRecordStatus.DRAFT);
        when(records.findById(5L)).thenReturn(Optional.of(record));
        assertThrows(AccessDeniedException.class,()->service.get(5L));
    }
    @Test void ownFinalizedRecordReadable(){
        user.setRole(role.PATIENT); record.setStatus(MedicalRecordStatus.FINALIZED);
        when(patients.findByUser_Id(1L)).thenReturn(Optional.of(patient));
        when(records.findById(5L)).thenReturn(Optional.of(record));
        assertEquals(5L,service.get(5L).id());
    }
    @Test void missingDiagnosisRejected(){
        record.setStatus(MedicalRecordStatus.DRAFT);
        when(records.findByIdForUpdate(5L)).thenReturn(Optional.of(record));
        assertThrows(BusinessRuleException.class,()->service.finalizeRecord(5L,0L));
        verify(records,never()).saveAndFlush(any());
    }
    @Test void staleVersionRejected(){
        record.setVersion(2L); when(records.findByIdForUpdate(5L)).thenReturn(Optional.of(record));
        assertThrows(BusinessRuleException.class,()->service.finalizeRecord(5L,1L));
    }
}
