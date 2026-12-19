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
class DoctorServiceTest {
    DoctorRepository repo=mock(DoctorRepository.class);
    DepartmentRepository departments=mock(DepartmentRepository.class);
    DoctorService service=new DoctorService(repo,mock(DoctorMapper.class),departments,mock(UserRepository.class));
    @Test void duplicateCodeRejected(){
        DoctorRequest r=new DoctorRequest(); r.setDoctorcode("DTEST");
        Doctor d=new Doctor(); d.setId(1L);
        when(repo.findByDoctorcode("DTEST")).thenReturn(Optional.of(d));
        assertThrows(DuplicateResourceException.class,()->service.add(r));
        verify(repo,never()).save(any());
    }
    @Test void headCannotBeDeactivated(){
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(new Doctor()));
        when(departments.findByHeadDoctor_Id(1L)).thenReturn(Optional.of(new Department()));
        assertThrows(BusinessRuleException.class,()->service.delete(1L));
        verify(repo,never()).save(any());
    }
    @Test void deactivationDisablesAvailability(){
        Doctor d=new Doctor(); d.setAvailable(true); d.setDoctorstatus(doctorstatus.ACTIVE);
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(d));
        service.delete(1L);
        assertEquals(doctorstatus.INACTIVE,d.getDoctorstatus());
        verify(repo).save(d);
    }
    @Test void missingDoctorRejected(){assertThrows(ResourceNotFound.class,()->service.getid(99L));}
}
