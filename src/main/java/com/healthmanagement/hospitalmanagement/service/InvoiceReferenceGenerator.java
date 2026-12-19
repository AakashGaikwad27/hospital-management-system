package com.healthmanagement.hospitalmanagement.service;

import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.Locale;

@Component
public class InvoiceReferenceGenerator {
 public String generate() { return "INV-"+UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT); }
}
