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
class PatientServiceTest {
    PatientRepository repo=mock(PatientRepository.class);
    UserRepository users=mock(UserRepository.class);
    PatientService service=new PatientService(repo,mock(PatientMapper.class),users);
    @Test void duplicateCodeRejected(){
        PatientRequest r=new PatientRequest(); r.setPatientcode("PTEST");
        Patient p=new Patient(); p.setId(1L);
        when(repo.findByPatientcode("PTEST")).thenReturn(Optional.of(p));
        assertThrows(DuplicateResourceException.class,()->service.add(r));
        verify(repo,never()).save(any());
    }
    @Test void linkedPatientCannotBeDeleted(){
        Patient p=new Patient(); p.setUser(new User());
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(p));
        assertThrows(BusinessRuleException.class,()->service.delete(1L));
        verify(repo,never()).delete(any(Patient.class));
    }
    @Test void wrongAccountRoleRejected(){
        User u=new User(); u.setRole(role.DOCTOR);
        when(users.findByIdForUpdate(2L)).thenReturn(Optional.of(u));
        assertThrows(BusinessRuleException.class,()->service.linkUserAccount(1L,2L));
        verifyNoInteractions(repo);
    }
    @Test void missingPatientRejected(){assertThrows(ResourceNotFound.class,()->service.getid(99L));}
}
