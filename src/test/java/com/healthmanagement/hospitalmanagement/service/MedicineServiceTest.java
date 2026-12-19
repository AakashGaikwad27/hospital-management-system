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
class MedicineServiceTest {
    MedicineRepository repo=mock(MedicineRepository.class);
    MedicineService service=new MedicineService(repo);
    MedicineRequest request=new MedicineRequest(" med01 "," Test medicine "," Generic "," 10 mg ",MedicineForm.TABLET);
    @Test void normalizesCode(){
        when(repo.saveAndFlush(any(Medicine.class))).thenAnswer(i->i.getArgument(0));
        assertEquals("MED01",service.create(request).code());
    }
    @Test void duplicateCodeRejected(){
        Medicine m=new Medicine(); m.setId(2L);
        when(repo.findByCodeIgnoreCase("MED01")).thenReturn(Optional.of(m));
        assertThrows(BusinessRuleException.class,()->service.create(request));
        verify(repo,never()).saveAndFlush(any());
    }
    @Test void staleUpdateRejected(){
        Medicine m=new Medicine(); m.setVersion(2L);
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(m));
        assertThrows(BusinessRuleException.class,()->service.update(1L,new MedicineUpdateRequest(request,true,1L)));
    }
    @Test void missingMedicineRejected(){assertThrows(ResourceNotFound.class,()->service.get(1L));}
}
