package com.github.erneo97.medical_clinic.mapper;

import com.github.erneo97.medical_clinic.dto.patient.EditPersonalDataCommand;
import com.github.erneo97.medical_clinic.dto.patient.PatientCreateCommand;
import com.github.erneo97.medical_clinic.dto.patient.PatientDto;
import com.github.erneo97.medical_clinic.model.Patient;
import com.github.erneo97.medical_clinic.model.User;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface PatientMapper {
     @Mapping(target = "email", source = "patient", qualifiedByName = "patientEmail")
     PatientDto toDto(Patient patient);

     List<PatientDto> toDto(List<Patient> patients);

     @Mapping(target = "id", ignore = true)
     @Mapping(source = "email", target = "user.email")
     Patient toPatient(PatientCreateCommand command);

     @Mapping(target = "id", ignore = true)
     @Mapping(target = "idCardNo", ignore = true)
     @Mapping(target = "user.email", source = "email")
     void updatePatient(EditPersonalDataCommand  command,  @MappingTarget Patient patient);

     @Named("patientEmail")
     default String getEmailFromPatient(Patient patient) {
          return patient.getEmail();
     }
}
