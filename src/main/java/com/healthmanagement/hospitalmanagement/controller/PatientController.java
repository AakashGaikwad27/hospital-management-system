package com.healthmanagement.hospitalmanagement.controller;

import com.healthmanagement.hospitalmanagement.API.API_Response;
import com.healthmanagement.hospitalmanagement.dto.PatientRequest;
import com.healthmanagement.hospitalmanagement.dto.PatientResponse;
import com.healthmanagement.hospitalmanagement.entity.Patient;
import com.healthmanagement.hospitalmanagement.service.PatientService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Timer;

@RestController
@RequestMapping("/patient")
@RequiredArgsConstructor
public class PatientController {

    private final PatientService service;

    //add
    @PostMapping("/add")
    public ResponseEntity<API_Response<PatientResponse>> add(@Valid @RequestBody PatientRequest pnt) {
        PatientResponse p=service.add(pnt);

        API_Response ap=new API_Response(HttpStatus.CREATED.value(), true,"Patient added successfully", LocalDateTime.now(),p);
        return ResponseEntity.status(HttpStatus.CREATED).body(ap);
    }

    //get patient details
    @GetMapping("/all")
    public List<PatientResponse> getall() {
        return service.getall();
    }

    //get patient detail by id
    @GetMapping("/{id}")
    public PatientResponse getid(@PathVariable Long id) {
        return service.getid(id);
    }

    //update patient
    @PutMapping("/update/{id}")
    public PatientResponse update(@Valid @RequestBody PatientRequest request,
                          @PathVariable Long id) {
        return service.update(request, id);
    }

    //delete
    @DeleteMapping("/delete/{id}")
    public String delete(@PathVariable Long id) {
        service.delete(id);
        return "Patient deleted successfully";
    }
}