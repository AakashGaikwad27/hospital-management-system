package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Exception.DuplicateResourceException;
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

    public PatientResponse add(PatientRequest pnt) {

        validateDuplicates(pnt, null);

        Patient patient = pm.toEntity(pnt);

        Patient savedPatient = pe.save(patient);

        log.info("Patient added successfully with ID: {}", savedPatient.getId());

        return pm.toResponse(savedPatient);
    }

    public List<PatientResponse> getall() {

        log.info("Fetching all patients");

        return pe.findAll()
                .stream()
                .map(pm::toResponse)
                .toList();
    }

    public PatientResponse getid(Long id) {

        log.info("Fetching patient with ID: {}", id);

        Patient patient = findPatientById(id);

        return pm.toResponse(patient);
    }

    public PatientResponse update(PatientRequest request, Long id) {

        log.info("Updating patient with ID: {}", id);

        Patient patient = findPatientById(id);

        validateDuplicates(request, id);

        pm.updatePatientFromRequest(request, patient);

        Patient updatedPatient = pe.save(patient);

        log.info("Patient updated successfully with ID: {}", id);

        return pm.toResponse(updatedPatient);
    }

    public String delete(Long id) {

        log.info("Deleting patient with ID: {}", id);

        Patient patient = findPatientById(id);

        pe.delete(patient);

        log.info("Patient deleted successfully with ID: {}", id);

        return "Patient deleted successfully";
    }

    private Patient findPatientById(Long id) {

        return pe.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFound("Patient not found with ID: " + id)
                );
    }

    private void validateDuplicates(PatientRequest request, Long id) {

        pe.findByPatientcode(request.getPatientcode())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Patient code already exists");
                });

        pe.findByEmail(request.getEmail())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Email already exists");
                });

        pe.findByMobile(request.getMobile())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Mobile number already exists");
                });

        pe.findByAadhar(request.getAadhar())
                .filter(existing -> !existing.getId().equals(id))
                .ifPresent(existing -> {
                    throw new DuplicateResourceException("Aadhaar number already exists");
                });
    }
}