package com.healthmanagement.hospitalmanagement.service;

import java.util.UUID;
import org.springframework.stereotype.Component;
@Component
public class AppointmentReferenceGenerator {
 public String generate(){ return "APT-"+UUID.randomUUID().toString().replace("-","").toUpperCase(java.util.Locale.ROOT); }
}
