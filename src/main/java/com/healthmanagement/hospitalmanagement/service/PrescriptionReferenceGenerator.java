package com.healthmanagement.hospitalmanagement.service;

import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.Locale;
@Component
public class PrescriptionReferenceGenerator {
    public String generate(){ return "RX-"+UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT); }
}
