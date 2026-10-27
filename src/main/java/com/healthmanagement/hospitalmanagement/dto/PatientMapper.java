package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.entity.Patient;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring", builder = @org.mapstruct.Builder(disableBuilder = true)
)
public interface PatientMapper {

    Patient toEntity(PatientRequest pt);
    PatientResponse toResponse(Patient s);

    void updatePatientFromRequest(PatientRequest req, @MappingTarget Patient pt);

}