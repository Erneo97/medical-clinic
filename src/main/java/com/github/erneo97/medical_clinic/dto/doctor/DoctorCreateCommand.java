package com.github.erneo97.medical_clinic.dto.doctor;

import com.github.erneo97.medical_clinic.model.Specialization;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record DoctorCreateCommand(
        @NotNull(message = "field is required")
        @Positive(message = "field value cannot be negative")
        Long userId,

        @NotBlank(message = "field is required")
        String firstName,

        @NotBlank(message = "field is required")
        String lastName,

        @NotNull(message = "field is required")
        Specialization specialization
) {
}
