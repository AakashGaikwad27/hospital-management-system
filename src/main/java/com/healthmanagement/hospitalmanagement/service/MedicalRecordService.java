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
import java.math.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly=true)
@PreAuthorize("hasAnyRole('DOCTOR','PATIENT')")
public class MedicalRecordService {
    private final MedicalRecordRepository records;
    private final MedicalRecordAmendmentRepository amendments;
    private final AppointmentRepository appointments;
    private final UserRepository users;
    private final DoctorRepository doctors;
    private final PatientRepository patients;
    private final MedicalRecordReferenceGenerator references;

    private User actor() {
        return users.findByEmailIgnoreCase(SecurityContextHolder.getContext().getAuthentication().getName()).orElseThrow(() -> new AccessDeniedException("Account unavailable"));
    }
    private Long doctorId(User u) { return doctors.findByUser_Id(u.getId()).orElseThrow(() -> new AccessDeniedException("Doctor profile not linked")).getId(); }
    private Long patientId(User u) { return patients.findByUser_Id(u.getId()).orElseThrow(() -> new AccessDeniedException("Patient profile not linked")).getId(); }
    private void require(boolean ok,String message) { if(!ok) throw new BusinessRuleException(message); }
    private void ownDoctor(User u,Appointment a) {
        if(u.getRole()!=role.DOCTOR || !doctorId(u).equals(a.getDoctor().getId())) throw new AccessDeniedException("Medical record access denied");
    }
    private void readable(User u,MedicalRecord m) {
        if(u.getRole()==role.DOCTOR) ownDoctor(u,m.getAppointment());
        else if(u.getRole()!=role.PATIENT || m.getStatus()!=MedicalRecordStatus.FINALIZED || !patientId(u).equals(m.getAppointment().getPatient().getId())) throw new AccessDeniedException("Medical record access denied");
    }
    private MedicalRecord find(Long id) { return records.findById(id).orElseThrow(() -> new ResourceNotFound("Medical record not found")); }
    private MedicalRecord lock(Long id,User u,Long version) {
        var m=records.findByIdForUpdate(id).orElseThrow(() -> new ResourceNotFound("Medical record not found"));
        ownDoctor(u,m.getAppointment());
        require(version!=null && m.getVersion()==version,"Medical record version conflict; reload the record");
        return m;
    }
    private MedicalRecordDetails details(MedicalRecord m) {
        return new MedicalRecordDetails(m.getSymptoms(),m.getDiagnosis(),m.getAllergies(),m.getTreatmentPlan(),m.getClinicalNotes(),m.getSystolic(),m.getDiastolic(),m.getHeartRate(),m.getTemperature(),m.getOxygenSaturation(),m.getHeightCm(),m.getWeightKg(),m.getFollowUpDate());
    }
    private void apply(MedicalRecord m,MedicalRecordDetails d) {
        require(d.systolic()==null || d.diastolic()==null || d.systolic()>d.diastolic(),"Systolic pressure must exceed diastolic pressure");
        require(d.followUpDate()==null || !d.followUpDate().isBefore(m.getAppointment().getAppointmentDate()),"Follow-up date precedes consultation");
        m.setSymptoms(d.symptoms()); m.setDiagnosis(d.diagnosis()); m.setAllergies(d.allergies()); m.setTreatmentPlan(d.treatmentPlan()); m.setClinicalNotes(d.clinicalNotes());
        m.setSystolic(d.systolic()); m.setDiastolic(d.diastolic()); m.setHeartRate(d.heartRate()); m.setTemperature(d.temperature()); m.setOxygenSaturation(d.oxygenSaturation()); m.setHeightCm(d.heightCm()); m.setWeightKg(d.weightKg()); m.setFollowUpDate(d.followUpDate());
        m.setBmi(d.heightCm()==null || d.weightKg()==null ? null : d.weightKg().multiply(BigDecimal.valueOf(10000)).divide(d.heightCm().pow(2),2,RoundingMode.HALF_UP));
    }
    private void complete(MedicalRecord m) { require(m.getDiagnosis()!=null && !m.getDiagnosis().isBlank(),"Diagnosis required for finalization"); }
    private MedicalRecordResponse response(MedicalRecord m) {
        var a=m.getAppointment(); return new MedicalRecordResponse(m.getId(),m.getReference(),a.getId(),a.getDoctor().getId(),a.getPatient().getId(),m.getStatus(),details(m),m.getBmi(),m.getCreatedAt(),m.getUpdatedAt(),m.getFinalizedAt(),m.getVersion());
    }
    private String snapshot(MedicalRecord m) {
        var d=details(m);
        var values=new LinkedHashMap<String,Object>();
        values.put("status",m.getStatus()); values.put("symptoms",d.symptoms()); values.put("diagnosis",d.diagnosis()); values.put("allergies",d.allergies()); values.put("treatmentPlan",d.treatmentPlan()); values.put("clinicalNotes",d.clinicalNotes()); values.put("systolic",d.systolic()); values.put("diastolic",d.diastolic()); values.put("heartRate",d.heartRate()); values.put("temperature",d.temperature()); values.put("oxygenSaturation",d.oxygenSaturation()); values.put("heightCm",d.heightCm()); values.put("weightKg",d.weightKg()); values.put("followUpDate",d.followUpDate()); values.put("bmi",m.getBmi()); values.put("finalizedAt",m.getFinalizedAt());
        var out=new StringJoiner(",","{","}"); values.forEach((k,v)->out.add(quote(k)+":"+(v==null?"null":v instanceof Number?v.toString():quote(v.toString())))); return out.toString();
    }
    private String quote(String s) {
        var b=new StringBuilder("\""); for(char c:s.toCharArray()) { if(c=='"'||c=='\\') b.append('\\').append(c); else if(c<32) b.append(String.format(Locale.ROOT,"\\u%04x",(int)c)); else b.append(c); } return b.append('"').toString();
    }
    private void audit(MedicalRecord m,User u,MedicalRecordAction action,String reason,String previous) {
        var h=new MedicalRecordAmendment(); h.setMedicalRecord(m); h.setActor(u); h.setAction(action); h.setReason(reason); h.setPreviousSnapshot(previous); h.setNewSnapshot(snapshot(m)); amendments.save(h);
    }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public MedicalRecordResponse create(MedicalRecordCreateRequest r) {
        var u=actor(); var a=appointments.findByIdForUpdate(r.appointmentId()).orElseThrow(() -> new ResourceNotFound("Appointment not found")); ownDoctor(u,a);
        require(a.getStatus()==AppointmentStatus.IN_PROGRESS || a.getStatus()==AppointmentStatus.COMPLETED,"Consultation must have started");
        require(!records.existsByAppointment_Id(a.getId()),"Medical record already exists");
        var m=new MedicalRecord(); m.setAppointment(a); m.setReference(references.generate()); apply(m,r.details()); records.saveAndFlush(m); audit(m,u,MedicalRecordAction.CREATED,null,null); return response(m);
    }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public MedicalRecordResponse update(Long id,MedicalRecordUpdateRequest r) {
        var u=actor(); var m=lock(id,u,r.version()); require(m.getStatus()==MedicalRecordStatus.DRAFT,"Only draft records can be edited"); var old=snapshot(m); apply(m,r.details()); records.saveAndFlush(m); audit(m,u,MedicalRecordAction.UPDATED,null,old); return response(m);
    }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public MedicalRecordResponse finalizeRecord(Long id,Long version) {
        var u=actor(); var m=lock(id,u,version); require(m.getStatus()==MedicalRecordStatus.DRAFT,"Record already finalized"); complete(m); var old=snapshot(m); m.setStatus(MedicalRecordStatus.FINALIZED); m.setFinalizedAt(LocalDateTime.now(ZoneId.of("Asia/Kolkata"))); records.saveAndFlush(m); audit(m,u,MedicalRecordAction.FINALIZED,null,old); return response(m);
    }
    @PreAuthorize("hasRole('DOCTOR')")
    @Transactional(isolation=Isolation.READ_COMMITTED)
    public MedicalRecordResponse amend(Long id,MedicalRecordAmendmentRequest r) {
        var u=actor(); var m=lock(id,u,r.version()); require(m.getStatus()==MedicalRecordStatus.FINALIZED,"Only finalized records can be amended"); require(r.reason()!=null&&!r.reason().isBlank(),"Amendment reason required"); var old=snapshot(m); apply(m,r.details()); complete(m); require(!old.equals(snapshot(m)),"Amendment must change clinical information"); records.saveAndFlush(m); audit(m,u,MedicalRecordAction.AMENDED,r.reason(),old); return response(m);
    }
    public MedicalRecordResponse get(Long id) { var m=find(id); readable(actor(),m); return response(m); }
    public Page<MedicalRecordResponse> list(int page,int size) {
        var u=actor(); var p=PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)),Sort.by(Sort.Direction.DESC,"createdAt","id"));
        return (u.getRole()==role.DOCTOR?records.findByAppointment_Doctor_Id(doctorId(u),p):records.findByAppointment_Patient_IdAndStatus(patientId(u),MedicalRecordStatus.FINALIZED,p)).map(this::response);
    }
    @PreAuthorize("hasRole('DOCTOR')")
    public Page<MedicalRecordAmendmentResponse> history(Long id,int page,int size) {
        var m=find(id); ownDoctor(actor(),m.getAppointment()); return amendments.findByMedicalRecord_IdOrderByCreatedAtAscIdAsc(id,PageRequest.of(Math.max(0,page),Math.max(1,Math.min(size,100)))).map(h->new MedicalRecordAmendmentResponse(h.getId(),h.getActor().getId(),h.getAction(),h.getReason(),h.getPreviousSnapshot(),h.getNewSnapshot(),h.getCreatedAt()));
    }
    @PreAuthorize("hasAnyRole('ADMIN','DOCTOR')")
    public Map<String,Long> statistics() {
        var u=actor();
        Long doctor=u.getRole()==role.DOCTOR?doctorId(u):null;
        var result=new LinkedHashMap<String,Long>();
        long total=0;
        for(var status:MedicalRecordStatus.values()) {
            long count=doctor==null?records.countByStatus(status):records.countByAppointment_Doctor_IdAndStatus(doctor,status);
            result.put(status.name(),count); total+=count;
        }
        result.put("TOTAL",total);
        return result;
    }
}
