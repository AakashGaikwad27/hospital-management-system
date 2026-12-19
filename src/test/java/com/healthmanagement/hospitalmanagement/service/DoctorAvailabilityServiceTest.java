package com.healthmanagement.hospitalmanagement.service;
import com.healthmanagement.hospitalmanagement.entity.*;
import com.healthmanagement.hospitalmanagement.repository.*;
import com.healthmanagement.hospitalmanagement.Enum.*;
import com.healthmanagement.hospitalmanagement.Exception.*;
import org.junit.jupiter.api.*;
import java.time.*;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class DoctorAvailabilityServiceTest {
    DoctorRepository doctors=mock(DoctorRepository.class);
    AppointmentRepository appointments=mock(AppointmentRepository.class);
    DoctorScheduleRepository schedules=mock(DoctorScheduleRepository.class);
    DoctorScheduleBreakRepository breaks=mock(DoctorScheduleBreakRepository.class);
    DoctorLeaveRepository leaves=mock(DoctorLeaveRepository.class);
    HospitalHolidayRepository holidays=mock(HospitalHolidayRepository.class);
    DoctorAvailabilityService service=new DoctorAvailabilityService(doctors,appointments,schedules,breaks,leaves,holidays);
    LocalDate date=LocalDate.now(ZoneId.of("Asia/Kolkata")).plusDays(2);
    Doctor doctor=new Doctor();
    @BeforeEach void setup(){ doctor.setAvailable(true); doctor.setDoctorstatus(doctorstatus.ACTIVE); when(doctors.findById(1L)).thenReturn(Optional.of(doctor)); }
    @Test void rejectsPastDate(){assertThrows(BusinessRuleException.class,()->service.getAvailability(1L,date.minusDays(3)));}
    @Test void unavailableDoctor(){doctor.setAvailable(false); assertEquals("DOCTOR_UNAVAILABLE",service.getAvailability(1L,date).reason());}
    @Test void holiday(){var h=new HospitalHoliday(); h.setActive(true); when(holidays.findByHolidayDate(date)).thenReturn(Optional.of(h)); assertEquals("HOSPITAL_HOLIDAY",service.getAvailability(1L,date).reason());}
    @Test void slotsExcludeBreak(){var shift=new DoctorSchedule(); shift.setId(2L); shift.setStartTime(LocalTime.of(9,0)); shift.setEndTime(LocalTime.of(10,0)); shift.setConsultationMinutes(30); var pause=new DoctorScheduleBreak(); pause.setStartTime(LocalTime.of(9,30)); pause.setEndTime(LocalTime.of(10,0)); when(schedules.findByDoctor_IdAndDayOfWeekAndActiveTrue(1L,date.getDayOfWeek())).thenReturn(List.of(shift)); when(breaks.findBySchedule_IdOrderByStartTimeAsc(2L)).thenReturn(List.of(pause)); var result=service.getAvailability(1L,date); assertEquals(1,result.slots().size()); assertEquals(LocalTime.of(9,0),result.slots().getFirst().startTime());}
}
