package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
public class MedicineService {
    private final MedicineRepository medicines;
    private MedicineResponse response(Medicine m) { return new MedicineResponse(m.getId(),m.getCode(),m.getName(),m.getGenericName(),m.getStrength(),m.getForm(),m.isActive(),m.getVersion()); }
    private void apply(Medicine m,MedicineRequest r) {
        String code=r.code().trim().toUpperCase(Locale.ROOT);
        medicines.findByCodeIgnoreCase(code).ifPresent(existing->{if(!Objects.equals(existing.getId(),m.getId())) throw new BusinessRuleException("Medicine code already exists");});
        m.setCode(code); m.setName(r.name().trim()); m.setGenericName(r.genericName().trim()); m.setStrength(r.strength().trim()); m.setForm(r.form());
    }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public MedicineResponse create(MedicineRequest r) { var m=new Medicine(); apply(m,r); return response(medicines.saveAndFlush(m)); }
    @PreAuthorize("hasRole('ADMIN')")
    @Transactional
    public MedicineResponse update(Long id,MedicineUpdateRequest r) {
        var m=medicines.findByIdForUpdate(id).orElseThrow(()->new ResourceNotFound("Medicine not found"));
        if(r.version()==null || m.getVersion()!=r.version()) throw new BusinessRuleException("Medicine version conflict");
        apply(m,r.medicine()); m.setActive(r.active()); return response(medicines.saveAndFlush(m));
    }
    public MedicineResponse get(Long id) { return response(medicines.findById(id).orElseThrow(()->new ResourceNotFound("Medicine not found"))); }
    public Page<MedicineResponse> list(String search,int page,int size) {
        var p=PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)),Sort.by("name","id"));
        return (search==null || search.isBlank()?medicines.findByActiveTrue(p):medicines.findByActiveTrueAndNameContainingIgnoreCase(search.trim(),p)).map(this::response);
    }
    @PreAuthorize("hasRole('ADMIN')")
    public Page<MedicineResponse> listAll(int page,int size) { return medicines.findAll(PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)),Sort.by("name","id"))).map(this::response); }
}
