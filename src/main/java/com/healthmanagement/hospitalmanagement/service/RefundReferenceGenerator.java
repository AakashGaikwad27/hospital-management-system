package com.healthmanagement.hospitalmanagement.service;

import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.Locale;

@Component
public class RefundReferenceGenerator {
 public String generate() { return "REF-"+UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT); }
}
