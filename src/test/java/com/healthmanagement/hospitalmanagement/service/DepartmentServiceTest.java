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
class DepartmentServiceTest {
    DepartmentRepository repo=mock(DepartmentRepository.class);
    DoctorRepository doctors=mock(DoctorRepository.class);
    DepartmentService service=new DepartmentService(repo,mock(DepartmentMapper.class),doctors,mock(DoctorMapper.class));
    @Test void departmentWithHeadCannotBeDeactivated(){
        Department d=new Department(); d.setHeadDoctor(new Doctor());
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(d));
        assertThrows(BusinessRuleException.class,()->service.delete(1L));
        verify(repo,never()).save(any());
    }
    @Test void departmentWithoutHeadCanBeDeactivated(){
        Department d=new Department(); d.setStatus(departmentstatus.ACTIVE);
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(d));
        service.delete(1L); assertEquals(departmentstatus.INACTIVE,d.getStatus()); verify(repo).save(d);
    }
    @Test void inactiveDepartmentRejectsDoctorAssignment(){
        Department d=new Department(); d.setStatus(departmentstatus.INACTIVE);
        when(repo.findByIdForUpdate(1L)).thenReturn(Optional.of(d));
        when(doctors.findByIdForUpdate(2L)).thenReturn(Optional.of(new Doctor()));
        assertThrows(BusinessRuleException.class,()->service.assignDoctor(1L,2L));
        verify(doctors,never()).save(any());
    }
    @Test void missingDepartmentRejected(){assertThrows(ResourceNotFound.class,()->service.getid(99L));}
}
