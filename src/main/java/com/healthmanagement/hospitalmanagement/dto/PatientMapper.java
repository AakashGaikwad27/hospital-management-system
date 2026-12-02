package com.healthmanagement.hospitalmanagement.dto;

import com.healthmanagement.hospitalmanagement.entity.Patient;
import org.mapstruct.Builder;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

@Mapper(
        componentModel = "spring",
        builder = @Builder(disableBuilder = true),
        unmappedTargetPolicy = ReportingPolicy.ERROR
)
public interface PatientMapper {

    @Mapping(target = "id", ignore = true)
    Patient toEntity(PatientRequest request);

    PatientResponse toResponse(Patient patient);

    @Mapping(target = "id", ignore = true)
    void updatePatientFromRequest(
            PatientRequest request,
            @MappingTarget Patient patient
    );
}