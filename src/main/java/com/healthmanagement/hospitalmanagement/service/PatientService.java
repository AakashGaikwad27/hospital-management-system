package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Exception.ResourceNotFound;
import com.healthmanagement.hospitalmanagement.dto.PatientMapper;
import com.healthmanagement.hospitalmanagement.dto.PatientRequest;
import com.healthmanagement.hospitalmanagement.dto.PatientResponse;
import com.healthmanagement.hospitalmanagement.entity.Patient;
import com.healthmanagement.hospitalmanagement.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class PatientService {

    private final PatientRepository pe;
    private final PatientMapper pm;

    // Add patient
    public PatientResponse add(PatientRequest pnt) {
        if (pe.findByPatientcode(pnt.getPatientcode()).isPresent()){
            log.warn("Duplicate patient");
            throw new ResourceNotFound("patient already exists");
        }

        if (pe.findByEmail(pnt.getEmail()).isPresent()){
            log.warn("Duplicate Email");
            throw new ResourceNotFound("Email already exists");
        }

        if (pe.findByMobile(pnt.getMobile()).isPresent()){
            log.warn("Duplicate mobile");
            throw new ResourceNotFound("mobile number already exists");
        }

        if (pe.findByAadhar(pnt.getAadhar()).isPresent()){
            log.warn("Duplicate Aadhar");
            throw new ResourceNotFound("aadhar number exists");
        }
        Patient pt=pm.toEntity(pnt);
        log.info("data added successfully");

        Patient s=pe.save(pt);
        return pm.toResponse(s);

    }

    // Get all patients
    public List<PatientResponse> getall() {
        log.info("fetching all details");
        List<Patient> pt= pe.findAll();
        return pt.stream().map(pm::toResponse).toList();
    }

    // Get patient by ID
    public PatientResponse getid(Long id) {
        log.info("fetching patients with id:{}",id);
        Patient pt=pe.findById(id).orElseThrow(()->new ResourceNotFound(id+"not found"));
        return pm.toResponse(pt);
//        return pe.findById(id)
//                .orElseThrow(() -> new RuntimeException("patient id not found"));
    }

    // Update patient
    public PatientResponse update(PatientRequest request,Long id) {
        log.debug("updated patient:{}",id);
        Patient pt=pe.findById(id).orElseThrow(()->new ResourceNotFound(id+"not found"));
        pm.updatePatientFromRequest(request,pt);
        Patient updated=pe.save(pt);
        log.info("updated successfully");
        return pm.toResponse(updated);

//        Patient oldPatient = pe.findById(id)
//                .orElseThrow(() -> new RuntimeException("patient id not found"));
//        pm.updatePatientFromRequest(request,oldPatient);
//        return pe.save(oldPatient);

    }

    // Delete patient
    public String delete(Long id) {
        log.info("delete patients with id:{}",id);
        Patient pt=pe.findById(id).orElseThrow(()-> new ResourceNotFound(id+"not found"));
        pe.delete(pt);
        return "deleted";
//        pe.deleteById(id);
    }
}


