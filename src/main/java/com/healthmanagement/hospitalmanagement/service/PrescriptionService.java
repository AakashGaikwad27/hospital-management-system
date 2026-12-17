package com.healthmanagement.hospitalmanagement.service;

import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import com.healthmanagement.hospitalmanagement.dto.*;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.data.domain.*;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
@PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
public class PrescriptionService {
    private final PrescriptionRepository prescriptions;
    private final PrescriptionHistoryRepository histories;
    private final MedicalRecordRepository records;
    private final MedicineRepository medicines;
    private final UserRepository users;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final PrescriptionReferenceGenerator references;
    private User actor(){ return users.findByEmailIgnoreCase(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(()->new AccessDeniedException("Account unavailable")); }
    private Long doctorId(User u){ return doctors.findByUser_Id(u.getId()).orElseThrow(()->new AccessDeniedException("Doctor profile not linked")).getId(); }
    private Long patientId(User u){ return patients.findByUser_Id(u.getId()).orElseThrow(()->new AccessDeniedException("Patient profile not linked")).getId(); }
    private void require(boolean ok,String message){ if(!ok) throw new BusinessRuleException(message); }
    private void own(User u,MedicalRecord m){ if(u.getRole()!=role.DOCTOR || !doctorId(u).equals(m.getAppointment().getDoctor().getId())) throw new AccessDeniedException("Prescription access denied"); }
    private Prescription find(Long id){ return prescriptions.findById(id).orElseThrow(()->new ResourceNotFound("Prescription not found")); }
    private Prescription lock(Long id,User u,Long version){ var p=prescriptions.findByIdForUpdate(id).orElseThrow(()->new ResourceNotFound("Prescription not found")); own(u,p.getMedicalRecord()); require(version!=null && p.getVersion()==version,"Prescription version conflict; reload prescription"); return p; }
    private LocalDateTime now(){ return LocalDateTime.now(ZoneId.of("Asia/Kolkata")); }
    private PrescriptionItemResponse item(PrescriptionItem i){ return new PrescriptionItemResponse(i.getId(),i.getMedicine().getId(),i.getMedicineName(),i.getGenericName(),i.getStrength(),i.getForm(),i.getDosage(),i.getFrequency(),i.getRoute(),i.getDurationDays(),i.getInstructions()); }
    private PrescriptionResponse response(Prescription p){ var a=p.getMedicalRecord().getAppointment(); return new PrescriptionResponse(p.getId(),p.getReference(),p.getMedicalRecord().getId(),a.getDoctor().getId(),a.getPatient().getId(),p.getStatus(),p.getInstructions(),p.getItems().stream().map(this::item).toList(),p.getCreatedAt(),p.getUpdatedAt(),p.getIssuedAt(),p.getCancelledAt(),p.getCancellationReason(),p.getVersion()); }
    private void apply(Prescription p,String instructions,List<PrescriptionItemRequest> items){
        require(items!=null && !items.isEmpty() && items.size()<=50,"Prescription requires 1 to 50 items");
        var ids=new TreeSet<Long>(); for(var r:items) ids.add(r.medicineId());
        var catalogue=new HashMap<Long,Medicine>();
        for(var id:ids){ var m=medicines.findByIdForUpdate(id).orElseThrow(()->new ResourceNotFound("Medicine not found")); require(m.isActive(),"Inactive medicine cannot be prescribed"); catalogue.put(id,m); }
        p.setInstructions(instructions); p.getItems().clear();
        for(var r:items){ var m=catalogue.get(r.medicineId()); var i=new PrescriptionItem(); i.setPrescription(p); i.setMedicine(m); i.setMedicineName(m.getName()); i.setGenericName(m.getGenericName()); i.setStrength(m.getStrength()); i.setForm(m.getForm()); i.setDosage(r.dosage()); i.setFrequency(r.frequency()); i.setRoute(r.route()); i.setDurationDays(r.durationDays()); i.setInstructions(r.instructions()); p.getItems().add(i); }
    }
    private String quote(String s){ var b=new StringBuilder("\""); for(char c:s.toCharArray()){ if(c=='"'||c=='\\') b.append('\\').append(c); else if(c<32) b.append(String.format(Locale.ROOT,"\\u%04x",(int)c)); else b.append(c); } return b.append('"').toString(); }
    private String json(Object v){ if(v==null)return "null"; if(v instanceof Number || v instanceof Boolean)return v.toString(); if(v instanceof Map<?,?> m){ var j=new StringJoiner(",","{","}"); m.forEach((k,x)->j.add(quote(k.toString())+":"+json(x))); return j.toString(); } if(v instanceof Collection<?> c){var j=new StringJoiner(",","[","]"); c.forEach(x->j.add(json(x))); return j.toString();} return quote(v.toString()); }
    private String snapshot(Prescription p){ var m=new LinkedHashMap<String,Object>(); m.put("reference",p.getReference()); m.put("status",p.getStatus()); m.put("instructions",p.getInstructions()); m.put("issuedAt",p.getIssuedAt()); m.put("cancelledAt",p.getCancelledAt()); m.put("cancellationReason",p.getCancellationReason()); var items=new ArrayList<Map<String,Object>>(); for(var i:p.getItems()){ var x=new LinkedHashMap<String,Object>(); x.put("medicineId",i.getMedicine().getId()); x.put("name",i.getMedicineName()); x.put("genericName",i.getGenericName()); x.put("strength",i.getStrength()); x.put("form",i.getForm()); x.put("dosage",i.getDosage()); x.put("frequency",i.getFrequency()); x.put("route",i.getRoute()); x.put("durationDays",i.getDurationDays()); x.put("instructions",i.getInstructions()); items.add(x); } m.put("items",items); return json(m); }
    private void audit(Prescription p,User u,PrescriptionAction action,String reason,String old){ var h=new PrescriptionHistory(); h.setPrescription(p); h.setActor(u); h.setAction(action); h.setReason(reason); h.setPreviousSnapshot(old); h.setNewSnapshot(snapshot(p)); histories.save(h); }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public PrescriptionResponse create(PrescriptionCreateRequest r){ var u=actor(); var m=records.findByIdForUpdate(r.medicalRecordId()).orElseThrow(()->new ResourceNotFound("Medical record not found")); own(u,m); require(m.getStatus()==MedicalRecordStatus.FINALIZED,"Medical record must be finalized"); require(!prescriptions.existsByMedicalRecord_IdAndStatusIn(m.getId(),List.of(PrescriptionStatus.DRAFT,PrescriptionStatus.ISSUED)),"An active prescription already exists"); var p=new Prescription(); p.setMedicalRecord(m); p.setReference(references.generate()); apply(p,r.instructions(),r.items()); prescriptions.saveAndFlush(p); audit(p,u,PrescriptionAction.CREATED,null,null); return response(p); }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public PrescriptionResponse update(Long id,PrescriptionUpdateRequest r){ var u=actor(); var p=lock(id,u,r.version()); require(p.getStatus()==PrescriptionStatus.DRAFT,"Only drafts can be edited"); var old=snapshot(p); apply(p,r.instructions(),r.items()); p.setUpdatedAt(now()); prescriptions.saveAndFlush(p); audit(p,u,PrescriptionAction.UPDATED,null,old); return response(p); }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public PrescriptionResponse issue(Long id,Long version){ var u=actor(); var p=lock(id,u,version); require(p.getStatus()==PrescriptionStatus.DRAFT,"Only drafts can be issued"); require(!p.getItems().isEmpty(),"Prescription requires medicines"); var ids=new TreeSet<Long>(); p.getItems().forEach(i->ids.add(i.getMedicine().getId())); for(var mid:ids){ var m=medicines.findByIdForUpdate(mid).orElseThrow(()->new ResourceNotFound("Medicine not found")); require(m.isActive(),"Prescription contains inactive medicine"); for(var i:p.getItems()) if(i.getMedicine().getId().equals(mid)) require(Objects.equals(i.getMedicineName(),m.getName()) && Objects.equals(i.getGenericName(),m.getGenericName()) && Objects.equals(i.getStrength(),m.getStrength()) && i.getForm()==m.getForm(),"Medicine details changed; review and update draft"); } var old=snapshot(p); p.setStatus(PrescriptionStatus.ISSUED); p.setIssuedAt(now()); prescriptions.saveAndFlush(p); audit(p,u,PrescriptionAction.ISSUED,null,old); return response(p); }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public PrescriptionResponse cancel(Long id,PrescriptionCancelRequest r){ var u=actor(); var p=lock(id,u,r.version()); require(p.getStatus()!=PrescriptionStatus.CANCELLED,"Prescription already cancelled"); require(r.reason()!=null && !r.reason().isBlank(),"Cancellation reason required"); var old=snapshot(p); p.setStatus(PrescriptionStatus.CANCELLED); p.setCancelledAt(now()); p.setCancellationReason(r.reason()); prescriptions.saveAndFlush(p); audit(p,u,PrescriptionAction.CANCELLED,r.reason(),old); return response(p); }
    public PrescriptionResponse get(Long id){ var p=find(id); var u=actor(); if(u.getRole()==role.DOCTOR) own(u,p.getMedicalRecord()); else if(u.getRole()!=role.PATIENT || p.getStatus()!=PrescriptionStatus.ISSUED || !patientId(u).equals(p.getMedicalRecord().getAppointment().getPatient().getId())) throw new AccessDeniedException("Prescription access denied"); return response(p); }
    public Page<PrescriptionResponse> list(int page,int size){ var u=actor(); var q=PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)),Sort.by(Sort.Direction.DESC,"createdAt","id")); return (u.getRole()==role.DOCTOR?prescriptions.findByMedicalRecord_Appointment_Doctor_Id(doctorId(u),q):prescriptions.findByMedicalRecord_Appointment_Patient_IdAndStatusIn(patientId(u),List.of(PrescriptionStatus.ISSUED),q)).map(this::response); }
    @PreAuthorize("hasRole('DOCTOR')")
    public Page<PrescriptionHistoryResponse> history(Long id,int page,int size){ var p=find(id); own(actor(),p.getMedicalRecord()); return histories.findByPrescription_IdOrderByCreatedAtAscIdAsc(id,PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)))).map(h->new PrescriptionHistoryResponse(h.getId(),h.getActor().getId(),h.getAction(),h.getReason(),h.getPreviousSnapshot(),h.getNewSnapshot(),h.getCreatedAt())); }
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Map<String,Long> statistics(){ var u=actor(); Long d=u.getRole()==role.DOCTOR?doctorId(u):null; var result=new LinkedHashMap<String,Long>(); long total=0; for(var s:PrescriptionStatus.values()){ long n=d==null?prescriptions.countByStatus(s):prescriptions.countByMedicalRecord_Appointment_Doctor_IdAndStatus(d,s); result.put(s.name(),n); total+=n; } result.put("TOTAL",total); return result; }
}
