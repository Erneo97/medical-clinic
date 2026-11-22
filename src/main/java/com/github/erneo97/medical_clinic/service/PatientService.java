package com.github.erneo97.medical_clinic.service;

import com.github.erneo97.medical_clinic.dto.patient.EditPasswordCommand;
import com.github.erneo97.medical_clinic.dto.patient.EditPersonalDataCommand;
import com.github.erneo97.medical_clinic.dto.patient.PatientCreateCommand;
import com.github.erneo97.medical_clinic.mapper.PatientMapper;
import com.github.erneo97.medical_clinic.model.Patient;
import com.github.erneo97.medical_clinic.model.Role;
import com.github.erneo97.medical_clinic.model.User;
import com.github.erneo97.medical_clinic.repository.PatientRepository;
import com.github.erneo97.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.erneo97.medical_clinic.exception.PatientNotFoundException;
import com.github.erneo97.medical_clinic.repository.UserRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PatientService {
    private final PatientRepository patientRepository;
    private final UserService userService;
    private final PatientMapper patientMapper;
    private final PasswordEncoder passwordEncoder;

    @Transactional(readOnly = true)
    public List<Patient> findAll() {
        return patientRepository.findAllWithUser();
    }

    @Transactional(readOnly = true)
    public Patient findById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new PatientNotFoundException(id));
    }

    @Transactional(readOnly = true)
    public Patient findByEmail(String email) {
        return patientRepository.findByUserEmailIgnoreCase(email)
                .orElseThrow(() -> new PatientNotFoundException(email));
    }

    @Transactional
    public Patient create(PatientCreateCommand command) {
        // Walidacja biznesowa: sprawdzamy, czy email nie jest już zajęty.
        // Wymaga dostępu do innych pacjentów, dlatego znajduje się w serwisie.
        // Walidację formalną danych wejściowych wykonuje już @Valid.
        if (userService.existsByEmailIgnoreCase(command.email())) {

            throw new PatientAlreadyExistsException(
                    "Patient with email already exists",
                    HttpStatus.CONFLICT
            );
        }
        User newUser = User.builder()
                .email(command.email())
                .password(passwordEncoder.encode(command.password()))
                .role(Role.PATIENT)
                .build();

        Patient patient = patientMapper.toPatient(command);
        patient.setUser(newUser);
        Patient savedPatient = patientRepository.save(patient);
        log.info("create {} patient", patient.getId());
        return  savedPatient;
    }

    @Transactional
    public Patient update(Long id, EditPersonalDataCommand command) {
        Patient patient = patientRepository.findById(id)
                        .orElseThrow(() -> new PatientNotFoundException(id));
        patientMapper.updatePatient(command, patient);
        log.info("patient {} data update", patient.getId());
        return patient;
    }

    @Transactional
    public void chanePassword(Long id, EditPasswordCommand command) {
        patientRepository.findById(id).orElseThrow( () -> new PatientNotFoundException(id) );
        patientRepository.updatePassword(id, passwordEncoder.encode(command.password()));
        log.info("patient {} change password", id);
    }

    @Transactional(readOnly = true)
    public void checkPatientExistOrThrowException(Long patientId) {
        if( !patientRepository.existsById(patientId)) {
            throw new PatientNotFoundException(patientId);
        }
    }

    @Transactional
    public void removeById(Long id) {
        existsPatientByIdIfNotThrowException(id);
        Patient patient = findById(id);
        userService.removeUser(patient.getId());
        patientRepository.deleteById(id);
        log.info("patient {} was delete", id);
    }

    @Transactional(readOnly = true)
    public List<Patient> searchByName(String fragment) {
        return patientRepository.searchByName(fragment);
    }

    private void existsPatientByIdIfNotThrowException(Long id) {
        if( !patientRepository.existsByIdAndUser_Role(id, Role.PATIENT)) {
            throw new PatientNotFoundException(id);
        }
    }
}
