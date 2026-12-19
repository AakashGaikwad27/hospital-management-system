package com.healthmanagement.hospitalmanagement.service;

import org.springframework.stereotype.Component;
import java.util.UUID;
import java.util.Locale;

@Component
public class PaymentReferenceGenerator {
 public String generate() { return "PAY-"+UUID.randomUUID().toString().replace("-", "").toUpperCase(Locale.ROOT); }
}
