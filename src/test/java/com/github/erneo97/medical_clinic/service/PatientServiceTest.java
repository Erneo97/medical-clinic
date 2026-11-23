package com.github.erneo97.medical_clinic.service;

import com.github.erneo97.medical_clinic.dto.patient.EditPasswordCommand;
import com.github.erneo97.medical_clinic.dto.patient.EditPersonalDataCommand;
import com.github.erneo97.medical_clinic.dto.patient.PatientCreateCommand;
import com.github.erneo97.medical_clinic.exception.PatientAlreadyExistsException;
import com.github.erneo97.medical_clinic.exception.PatientNotFoundException;
import com.github.erneo97.medical_clinic.mapper.PatientMapper;
import com.github.erneo97.medical_clinic.model.Patient;
import com.github.erneo97.medical_clinic.model.Role;
import com.github.erneo97.medical_clinic.model.User;
import com.github.erneo97.medical_clinic.repository.PatientRepository;
import com.github.erneo97.medical_clinic.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import static org.mockito.ArgumentMatchers.eq;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserService userService;

    @Mock
    private PatientMapper patientMapper;

    @Spy
    private PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @InjectMocks
    private PatientService patientService;


    @Test
    public void findById_patientExists_returnsPatient() {
        // given
        Patient patient = Patient.builder()
                .id(1L)
                .firstName("Jan")
                .build();
        when(patientRepository.findById(1L))
                .thenReturn(Optional.ofNullable(patient));

        // when
        Patient result = patientService.findById(1L);

        // then
        assertEquals("Jan", result.getFirstName());
        assertEquals(1L, result.getId());
    }

    @Test
    public void findByEmail_patientExists_returnsPatient() {
        // given
        String searchEmail = "jan.testowy@testowy.pl";
        Patient patient = this.getPatientWithEmail(searchEmail, "Jan", "Testowy");
        when(patientRepository.findByUserEmailIgnoreCase(searchEmail))
                .thenReturn(Optional.ofNullable(patient));

        // when
        Patient result = patientService.findByEmail(searchEmail);

        // then
        assertEquals(searchEmail, result.getEmail());
    }

    @Test
    void findByEmail_patientNotExists_throwsPatientNotFoundException() {
        // given
        String email = "unknown@test.pl";
        when(patientRepository.findByUserEmailIgnoreCase(email))
                .thenReturn(Optional.empty());

        // when
        assertThatThrownBy(() -> patientService.findByEmail(email))
                .isInstanceOf(PatientNotFoundException.class);

        // then
        verify(patientRepository).findByUserEmailIgnoreCase(email);
    }

    @Test
    public void findAll_twoPatientsExists_returnsBoth() {
        // given
        Patient p1 = Patient.builder().id(1L).firstName("Jan").build();
        Patient p2 = Patient.builder().id(2L).firstName("Anna").build();
        when(patientRepository.findAllWithUser())
                .thenReturn(List.of(p1, p2));

        // when
        List<Patient> result = patientService.findAll();

        // then
        assertEquals(2, result.size());
        assertEquals("Jan", result.get(0).getFirstName());
        assertEquals("Anna", result.get(1).getFirstName());
    }

    @Test
    public void searchByName_patientWithPartLastnameExists_returnsPatients() {
        // given
        Patient p1 = Patient.builder().id(1L).lastName("Antracyt").build();
        Patient p2 = Patient.builder().id(2L).lastName("Antropolog").build();

        when(patientRepository.searchByName("an"))
                .thenReturn(List.of(p1, p2));
        // when
        List<Patient> result = patientService.searchByName("an");

        // then
        assertEquals(2, result.size());
    }

    @Test
    void create_newEmail_savesPatientWithAccount() {
        // given
        String email = "test@test.test";
        PatientCreateCommand command = PatientCreateCommand.builder().email(email).build();
        Patient mapped = getPatientWithEmail(email, "", "");

        when(patientRepository.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        when(patientMapper.toPatient(command)).thenReturn(mapped);

        // when
        Patient result = patientService.create(command);

        // then
        assertEquals(email, result.getEmail());
        verify(patientRepository).save(mapped);
    }

    @Test
    void create_emailTaken_throwsPatientAlreadyExists() {
        // given
        PatientCreateCommand command = new PatientCreateCommand("jan.nowak@test.test", "Password1234!", "ABC123456", "Jan", "Nowak", "1234567890", LocalDate.of(1997, 9, 7));
        when(userService.existsByEmailIgnoreCase("jan.nowak@test.test")).thenThrow(new PatientAlreadyExistsException("Patient with email already exists"));

        // when
        PatientAlreadyExistsException exception =
                assertThrows(PatientAlreadyExistsException.class, () -> patientService.create(command));

        //then
        assertEquals("Patient with email already exists",
                exception.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    void deleteById_removePatient_PatientNotExistsAnymore() {
        // given
        Long patientId = 1L;
        Patient patient = Patient.builder().id(patientId).build();
        when(patientRepository.existsByIdAndUser_Role(patientId, Role.PATIENT)).thenReturn(true);
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        // when
        patientService.removeById(patientId);

        // then
        verify(patientRepository).deleteById(patientId);
    }

    @Test
    public void changePassword_patientExists_setsNewPassword() {
        // given
        final String oldPassword = "oldPassword123!",
                newPassword = passwordEncoder.encode("newPassword123!");
        getPatientWithPassword(oldPassword);
        EditPasswordCommand editPasswordCommand = new EditPasswordCommand(newPassword);
        when(patientRepository.findById(1L)).thenReturn(Optional.of(getPatientWithPassword(newPassword)));

        // when
        patientService.chanePassword(1L, editPasswordCommand);

        // then
        ArgumentCaptor<String> passwordCaptor = ArgumentCaptor.forClass(String.class);
        verify(patientRepository).updatePassword(eq(1L), passwordCaptor.capture());
        String encodedPassword = passwordCaptor.getValue();

        assertNotEquals(newPassword, encodedPassword);
        assertTrue(passwordEncoder.matches(newPassword, encodedPassword));
    }

    private Patient getPatientWithPassword(final String password) {
        User account = User.builder().password(password).build();
        return Patient.builder().id(1L).user(account).build();
    }

    private Patient getPatientWithEmail(final String email, String firstName, String lastName) {
        User account = User.builder()
                .email(email)
                .build();

        return Patient.builder()
                .user(account)
                .firstName(firstName)
                .lastName(lastName)
                .id(1L)
                .build();
    }

    @Test
    void update_patientExists_updatesPatient() {
        // given
        Long patientId = 1L;
        Patient patient = getPatientWithEmail("jan@test.pl", "Jan", "Kowalski");
        EditPersonalDataCommand command = new EditPersonalDataCommand("jan@test.pl", "Adam", "Kowalski", "123456789", LocalDate.of(1997, 9, 7));
        when(patientRepository.findById(patientId))
                .thenReturn(Optional.of(patient));


        // when
        Patient result = patientService.update(patientId, command);

        // then
        verify(patientMapper).updatePatient(command, patient);
        assertSame(patient, result);
    }

    @Test
    void update_patientNotExists_throwsPatientNotFoundException() {
        // given
        Long patientId = 1L;

        EditPersonalDataCommand command = new EditPersonalDataCommand(
                "jan@test.pl",
                "Adam",
                "Kowalski",
                "123456789",
                LocalDate.of(1997, 9, 7)
        );

        when(patientRepository.findById(patientId))
                .thenReturn(Optional.empty());

        // when & then
        assertThatThrownBy(() -> patientService.update(patientId, command))
                .isInstanceOf(PatientNotFoundException.class);
    }
}