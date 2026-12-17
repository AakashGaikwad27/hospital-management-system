package com.healthmanagement.hospitalmanagement.service;
import com.healthmanagement.hospitalmanagement.Enum.AppointmentStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;
import org.springframework.web.util.HtmlUtils;
import java.time.*;
@Service
@RequiredArgsConstructor
@Slf4j
public class AppointmentNotificationService {
    private final EmailService email;
    public void afterCommit(String recipient,String reference,AppointmentStatus status,LocalDate date,LocalTime time) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) throw new IllegalStateException("Appointment transaction required");
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override public void afterCommit() {
                try {
                    email.sendHtmlEmail(recipient,"Hospital appointment update", "<p>Appointment reference: "+HtmlUtils.htmlEscape(reference)+"</p><p>Status: "+status+"</p><p>Date: "+date+" at "+time+" (IST)</p>");
                } catch (RuntimeException ex) { log.warn("Appointment notification delivery failed: {}",ex.getClass().getSimpleName()); }
            }
        });
    }
}
