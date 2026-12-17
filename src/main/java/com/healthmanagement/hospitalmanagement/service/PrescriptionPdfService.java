package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.PrescriptionStatus;
import com.healthmanagement.hospitalmanagement.Exception.*;
import com.healthmanagement.hospitalmanagement.repository.MedicalRecordRepository;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.awt.Color;
import java.time.format.DateTimeFormatter;

@Service
@RequiredArgsConstructor
public class PrescriptionPdfService {
    private final PrescriptionService prescriptions;
    private final MedicalRecordRepository records;
    @Value("${hospital.name:Hospital Management System}")
    private String hospitalName;
    @Value("${hospital.pdf.font:C:/Windows/Fonts/arial.ttf}")
    private String fontPath;
    private String text(Object value) { return value==null?"-":value.toString(); }
    private Paragraph paragraph(String value,Font font) {
        if(value.codePoints().anyMatch(c->c!=10 && c!=13 && !font.getBaseFont().charExists(c))) throw new BusinessRuleException("Prescription contains characters unsupported by the configured PDF font");
        return new Paragraph(value,font);
    }
    @Transactional(readOnly=true)
    @PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
    public byte[] generate(Long id) {
        var rx=prescriptions.get(id);
        if(rx.status()!=PrescriptionStatus.ISSUED) throw new BusinessRuleException("Only issued prescriptions can be downloaded");
        var a=records.findById(rx.medicalRecordId()).orElseThrow(()->new ResourceNotFound("Medical record not found")).getAppointment();
        var doctor=a.getDoctor(); var patient=a.getPatient();
        var out=new ByteArrayOutputStream();
        var doc=new Document(PageSize.A4,42,42,42,42);
        try {
            var base=BaseFont.createFont(fontPath,BaseFont.IDENTITY_H,BaseFont.EMBEDDED);
            var title=new Font(base,19,Font.BOLD,new Color(22,67,88));
            var heading=new Font(base,12,Font.BOLD,new Color(22,67,88));
            var body=new Font(base,10);
            PdfWriter.getInstance(doc,out);
            doc.open();
            doc.add(paragraph(hospitalName,title));
            doc.add(paragraph("PRESCRIPTION | "+rx.reference(),heading));
            doc.add(paragraph("Issued: "+rx.issuedAt().format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"))+" IST",body));
            doc.add(paragraph("Doctor: "+doctor.getFirstname()+" "+doctor.getLastname()+" | "+doctor.getSpecialization(),body));
            doc.add(paragraph("Registration: "+doctor.getRegistrationnumber(),body));
            doc.add(paragraph("Patient: "+patient.getFirstname()+" "+patient.getLastname()+" | ID: "+patient.getPatientcode(),body));
            doc.add(paragraph("Consultation: "+a.getAppointmentDate(),body));
            int n=0;
            for(var i:rx.items()) {
                var h=paragraph(++n+". "+i.medicineName()+" ("+i.genericName()+") "+i.strength()+" | "+i.form(),heading); h.setSpacingBefore(12); doc.add(h);
                doc.add(paragraph("Dosage: "+i.dosage()+" | Frequency: "+i.frequency(),body));
                doc.add(paragraph("Route: "+i.route()+" | Duration: "+i.durationDays()+" days",body));
                doc.add(paragraph("Instructions: "+text(i.instructions()),body));
            }
            var notes=paragraph("Doctor's instructions",heading); notes.setSpacingBefore(14); doc.add(notes);
            doc.add(paragraph(text(rx.instructions()),body));
            doc.add(paragraph("Electronically generated record. Not digitally signed. Verify current prescription status in the hospital system.",body));
            doc.close();
            return out.toByteArray();
        } catch (java.io.IOException | DocumentException ex) {
            throw new IllegalStateException("Unable to generate prescription PDF",ex);
        } finally { if(doc.isOpen()) doc.close(); }
    }
}
