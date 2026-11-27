package com.github.erneo97.medical_clinic.exception;

import org.springframework.http.HttpStatus;

public class InvalidVisitException extends MedicalClinicException {
    public InvalidVisitException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
