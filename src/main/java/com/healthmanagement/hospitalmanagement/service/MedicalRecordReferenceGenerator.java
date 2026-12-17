package com.healthmanagement.hospitalmanagement.service;

import java.util.UUID;
import java.util.Locale;
import org.springframework.stereotype.Component;
@Component
public class MedicalRecordReferenceGenerator {
    public String generate(){ return "MED-"+UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT); }
}
