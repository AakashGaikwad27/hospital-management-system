package com.healthmanagement.hospitalmanagement.service;


import com.healthmanagement.hospitalmanagement.entity.Doctor;
import com.healthmanagement.hospitalmanagement.repository.DoctorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private final DoctorRepository dr;

    public Doctor add(Doctor dnt){
        return dr.save(dnt);
    }

    public List<Doctor> getall(){
        return dr.findAll();
    }
}
