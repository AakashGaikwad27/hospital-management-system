package com.healthmanagement.hospitalmanagement.service;
import com.healthmanagement.hospitalmanagement.Enum.InvoiceStatus;
import com.healthmanagement.hospitalmanagement.Exception.BusinessRuleException;
import com.lowagie.text.*;
import com.lowagie.text.pdf.*;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.io.ByteArrayOutputStream;
import java.util.ArrayList;
import java.util.List;
@Service
@RequiredArgsConstructor
public class BillingPdfService {
    private final BillingService billing;
    @Value("${hospital.name:Hospital Management System}") private String hospitalName;
    @Value("${hospital.pdf.font:C:/Windows/Fonts/arial.ttf}") private String fontPath;
    @Transactional(readOnly=true)
    public byte[] invoice(Long id,Long actorId) {
        var i=billing.getInvoice(id,actorId);
        if(i.status()==InvoiceStatus.DRAFT) throw new BusinessRuleException("Draft invoices cannot be downloaded");
        List<String> lines=new ArrayList<>();
        lines.add("Invoice: "+i.reference()); lines.add("Status: "+i.status()); lines.add("Patient ID: "+i.patientId()); lines.add("Appointment ID: "+i.appointmentId()); lines.add("Issued: "+i.issuedAt()+" IST");
        for(var item:i.items()) lines.add(item.description()+" | Qty: "+item.quantity()+" | Unit: INR "+item.unitPrice()+" | Amount: INR "+item.amount());
        lines.add("Subtotal: INR "+i.subtotal()); lines.add("Discount: INR "+i.discountAmount()); lines.add("Tax: INR "+i.taxAmount()+" ("+i.taxRate()+"%)"); lines.add("Total: INR "+i.totalAmount()); lines.add("Net paid: INR "+i.paidAmount()); lines.add("Refunded: INR "+i.refundedAmount()); lines.add("Outstanding: INR "+i.balanceAmount());
        if(i.status()==InvoiceStatus.CANCELLED) lines.add("CANCELLED - Not payable");
        return render("Invoice",lines);
    }
    @Transactional(readOnly=true)
    public byte[] receipt(Long id,Long actorId) {
        var p=billing.getPayment(id,actorId); var i=billing.getInvoice(p.invoiceId(),actorId);
        return render("Payment receipt",List.of("Receipt: "+p.reference(),"Invoice: "+i.reference(),"Patient ID: "+i.patientId(),"Recorded: "+p.createdAt()+" IST","Method: "+p.method(),"Status: "+p.status(),"Amount: INR "+p.amount(),"Refunded: INR "+p.refundedAmount(),"Net payment: INR "+p.amount().subtract(p.refundedAmount()),"Internal payment record; not proof of bank settlement."));
    }
    private byte[] render(String title,List<String> lines) {
        var out=new ByteArrayOutputStream(); var doc=new Document(PageSize.A4,42,42,42,42);
        try {
            var base=BaseFont.createFont(fontPath,BaseFont.IDENTITY_H,BaseFont.EMBEDDED);
            var heading=new Font(base,18,Font.BOLD); var body=new Font(base,11);
            PdfWriter.getInstance(doc,out); doc.open(); doc.add(new Paragraph(hospitalName,heading)); doc.add(new Paragraph(title,heading));
            for(String line:lines) { if(line.codePoints().anyMatch(c->c!=10 && c!=13 && !base.charExists(c))) throw new BusinessRuleException("Unsupported PDF font character"); var paragraph=new Paragraph(line,body); paragraph.setSpacingAfter(7); doc.add(paragraph); }
            doc.add(new Paragraph("Electronically generated; not digitally signed.",body)); doc.close(); return out.toByteArray();
        } catch(java.io.IOException | DocumentException e) { throw new IllegalStateException("Unable to generate billing PDF",e); } finally { if(doc.isOpen()) doc.close(); }
    }
}
