package com.healthmanagement.hospitalmanagement.service;
import com.healthmanagement.hospitalmanagement.dto.DoctorAvailabilityResponse;
import com.healthmanagement.hospitalmanagement.repository.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.security.access.prepost.PreAuthorize;
import java.time.*;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
@PreAuthorize("hasAnyRole('ADMIN','DOCTOR','PATIENT','RECEPTIONIST')")
public class DoctorAvailabilityService {
    private final DoctorRepository doctors;
    private final AppointmentRepository appointments;
    private final DoctorScheduleRepository schedules;
    private final DoctorScheduleBreakRepository breaks;
    private final DoctorLeaveRepository leaves;
    private final HospitalHolidayRepository holidays;

    public DoctorAvailabilityResponse getAvailability(Long doctorId, LocalDate date) {
        var now = ZonedDateTime.now(ZoneId.of("Asia/Kolkata"));
        if (date == null || date.isBefore(now.toLocalDate()) || date.isAfter(now.toLocalDate().plusDays(90)))
            throw new BusinessRuleException("Date must be within the next 90 days");
        var doctor = doctors.findById(doctorId).orElseThrow(() -> new ResourceNotFound("Doctor not found"));
        if (!doctor.isAvailable() || doctor.getDoctorstatus() != doctorstatus.ACTIVE ||
            (doctor.getDepartment() != null && doctor.getDepartment().getStatus() != departmentstatus.ACTIVE))
            return new DoctorAvailabilityResponse(doctorId,date,"DOCTOR_UNAVAILABLE",List.of());
        if (holidays.findByHolidayDate(date).filter(h -> h.isActive()).isPresent())
            return new DoctorAvailabilityResponse(doctorId,date,"HOSPITAL_HOLIDAY",List.of());
        if (!leaves.findByDoctor_IdAndActiveTrueAndStartDateLessThanEqualAndEndDateGreaterThanEqual(doctorId,date,date).isEmpty())
            return new DoctorAvailabilityResponse(doctorId,date,"DOCTOR_ON_LEAVE",List.of());
        List<DoctorAvailabilityResponse.Slot> result = new ArrayList<>();
        for (var shift : schedules.findByDoctor_IdAndDayOfWeekAndActiveTrue(doctorId,date.getDayOfWeek())) {
            var pauses = breaks.findBySchedule_IdOrderByStartTimeAsc(shift.getId());
            int duration = shift.getConsultationMinutes();
            if (duration < 5 || duration > 120) throw new BusinessRuleException("Invalid consultation duration");
            for (LocalTime start = shift.getStartTime(); Duration.between(start,shift.getEndTime()).toMinutes() >= duration; start = start.plusMinutes(duration)) {
                LocalTime end = start.plusMinutes(duration);
                LocalTime slotStart = start;
                if (date.equals(now.toLocalDate()) && !start.isAfter(now.toLocalTime())) continue;
                if (pauses.stream().anyMatch(b -> slotStart.isBefore(b.getEndTime()) && b.getStartTime().isBefore(end))) continue;
                if (!appointments.findDoctorConflicts(doctorId,date,start,end,EnumSet.of(AppointmentStatus.PENDING,AppointmentStatus.CONFIRMED,AppointmentStatus.CHECKED_IN,AppointmentStatus.IN_PROGRESS,AppointmentStatus.COMPLETED)).isEmpty()) continue;
                result.add(new DoctorAvailabilityResponse.Slot(shift.getId(),start,end));
            }
        }
        result.sort(Comparator.comparing(DoctorAvailabilityResponse.Slot::startTime));
        return new DoctorAvailabilityResponse(doctorId,date,result.isEmpty()?"NO_AVAILABLE_SLOTS":"AVAILABLE",List.copyOf(result));
    }
}
