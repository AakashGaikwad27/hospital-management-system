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
    @Mapping(target = "user", ignore = true)
    Patient toEntity(PatientRequest request);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "accountLinked", expression = "java(patient.getUser() != null)")
    PatientResponse toResponse(Patient patient);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "user", ignore = true)
    void updatePatientFromRequest(
            PatientRequest request,
            @MappingTarget Patient patient
    );
}