package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class PatientServiceImplTest {
    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientServiceImpl patientService;

    private Patient existingPatient;

    @BeforeEach
    void setUp() {
        existingPatient = Patient.builder()
                .id(1L)
                .fullName("Aisha Patient")
                .email("aisha@example.com")
                .phone("0590000000")
                .address("Nablus")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .active(true)
                .build();
    }

    @Test
    @DisplayName("createPatient: should create patient when email and fullName are valid and email not used")
    void createPatient_success() {

        Patient newPatient = Patient.builder()
                .fullName("New Patient")
                .email("new.patient@example.com")
                .phone("0591111111")
                .address("Ramallah")
                .dateOfBirth(LocalDate.of(1999, 5, 10))
                .build();

        when(patientRepository.existsByEmail("new.patient@example.com")).thenReturn(false);

        Patient saved = Patient.builder()
                .id(10L)
                .fullName(newPatient.getFullName())
                .email(newPatient.getEmail())
                .phone(newPatient.getPhone())
                .address(newPatient.getAddress())
                .dateOfBirth(newPatient.getDateOfBirth())
                .active(true)
                .build();

        when(patientRepository.save(any(Patient.class))).thenReturn(saved);


        Patient result = patientService.createPatient(newPatient);


        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.isActive()).isTrue();
        assertThat(result.getEmail()).isEqualTo("new.patient@example.com");
        assertThat(result.getFullName()).isEqualTo("New Patient");

        verify(patientRepository, times(1)).existsByEmail("new.patient@example.com");
        verify(patientRepository, times(1)).save(any(Patient.class));
    }

    @Test
    @DisplayName("createPatient: should throw IllegalArgumentException when email is null")
    void createPatient_missingEmailThrows() {

        Patient newPatient = Patient.builder()
                .fullName("No Email")
                .email(null)
                .build();


        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.createPatient(newPatient)
        );

        assertThat(ex.getMessage()).contains("Patient email is required");
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("createPatient: should throw IllegalArgumentException when fullName is null or blank")
    void createPatient_missingFullNameThrows() {

        Patient newPatient1 = Patient.builder()
                .fullName(null)
                .email("test1@example.com")
                .build();

        Patient newPatient2 = Patient.builder()
                .fullName("   ")
                .email("test2@example.com")
                .build();


        IllegalArgumentException ex1 = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.createPatient(newPatient1)
        );
        IllegalArgumentException ex2 = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.createPatient(newPatient2)
        );

        assertThat(ex1.getMessage()).contains("Patient full name is required");
        assertThat(ex2.getMessage()).contains("Patient full name is required");

        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("createPatient: should throw IllegalStateException when email already exists")
    void createPatient_duplicateEmailThrows() {

        Patient newPatient = Patient.builder()
                .fullName("Duplicate Email")
                .email("aisha@example.com")
                .build();

        when(patientRepository.existsByEmail("aisha@example.com")).thenReturn(true);


        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> patientService.createPatient(newPatient)
        );

        assertThat(ex.getMessage()).contains("already exists");
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("updatePatient: should update fields and handle email change when unique")
    void updatePatient_success() {

        Long patientId = 1L;

        Patient updated = Patient.builder()
                .fullName("Updated Name")
                .email("new.email@example.com")
                .phone("0592222222")
                .address("Jerusalem")
                .dateOfBirth(LocalDate.of(1998, 3, 15))
                .build();

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(existingPatient));
        when(patientRepository.existsByEmail("new.email@example.com")).thenReturn(false);
        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        Patient result = patientService.updatePatient(patientId, updated);


        assertThat(result.getFullName()).isEqualTo("Updated Name");
        assertThat(result.getEmail()).isEqualTo("new.email@example.com");
        assertThat(result.getPhone()).isEqualTo("0592222222");
        assertThat(result.getAddress()).isEqualTo("Jerusalem");
        assertThat(result.getDateOfBirth()).isEqualTo(LocalDate.of(1998, 3, 15));

        verify(patientRepository).findById(patientId);
        verify(patientRepository).existsByEmail("new.email@example.com");
        verify(patientRepository).save(any(Patient.class));
    }

    @Test
    @DisplayName("updatePatient: should throw IllegalStateException when new email already used by another patient")
    void updatePatient_duplicateEmailThrows() {

        Long patientId = 1L;

        Patient updated = Patient.builder()
                .email("used@example.com")
                .build();

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(existingPatient));
        when(patientRepository.existsByEmail("used@example.com")).thenReturn(true);


        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> patientService.updatePatient(patientId, updated)
        );

        assertThat(ex.getMessage()).contains("Another patient already exists with this email");
        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("deactivatePatient: should set active to false when patient is active")
    void deactivatePatient_success() {

        Long patientId = 1L;
        existingPatient.setActive(true);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(existingPatient));


        patientService.deactivatePatient(patientId);


        assertThat(existingPatient.isActive()).isFalse();
        verify(patientRepository).save(existingPatient);
    }

    @Test
    @DisplayName("deactivatePatient: should do nothing when patient already inactive")
    void deactivatePatient_alreadyInactive() {

        Long patientId = 1L;
        existingPatient.setActive(false);

        when(patientRepository.findById(patientId)).thenReturn(Optional.of(existingPatient));


        patientService.deactivatePatient(patientId);


        verify(patientRepository, never()).save(any(Patient.class));
    }

    @Test
    @DisplayName("getPatientById: should return patient when exists")
    void getPatientById_found() {

        Long patientId = 1L;
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(existingPatient));


        Patient result = patientService.getPatientById(patientId);


        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(patientId);
        assertThat(result.getEmail()).isEqualTo("aisha@example.com");
    }

    @Test
    @DisplayName("getPatientById: should throw IllegalArgumentException when not found")
    void getPatientById_notFoundThrows() {

        Long patientId = 99L;
        when(patientRepository.findById(patientId)).thenReturn(Optional.empty());


        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.getPatientById(patientId)
        );

        assertThat(ex.getMessage()).contains("Patient not found with id");
    }

    @Test
    @DisplayName("getPatientByEmail: should return patient when exists")
    void getPatientByEmail_found() {

        String email = "aisha@example.com";
        when(patientRepository.findByEmail(email)).thenReturn(Optional.of(existingPatient));


        Patient result = patientService.getPatientByEmail(email);


        assertThat(result).isNotNull();
        assertThat(result.getEmail()).isEqualTo(email);
    }

    @Test
    @DisplayName("getPatientByEmail: should throw IllegalArgumentException when not found")
    void getPatientByEmail_notFoundThrows() {

        String email = "unknown@example.com";
        when(patientRepository.findByEmail(email)).thenReturn(Optional.empty());


        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> patientService.getPatientByEmail(email)
        );

        assertThat(ex.getMessage()).contains("Patient not found with email");
    }

    @Test
    @DisplayName("getAllPatients: should return list from repository")
    void getAllPatients_returnsList() {

        Patient p2 = Patient.builder()
                .id(2L)
                .fullName("Another")
                .email("another@example.com")
                .active(true)
                .build();

        when(patientRepository.findAll()).thenReturn(List.of(existingPatient, p2));


        List<Patient> result = patientService.getAllPatients();


        assertThat(result).hasSize(2);
        verify(patientRepository).findAll();
    }

    @Test
    @DisplayName("getActivePatients: should return only patients with active=true")
    void getActivePatients_filtersActive() {

        Patient active1 = Patient.builder()
                .id(1L)
                .fullName("Active 1")
                .email("a1@example.com")
                .active(true)
                .build();

        Patient inactive = Patient.builder()
                .id(2L)
                .fullName("Inactive")
                .email("inactive@example.com")
                .active(false)
                .build();

        Patient active2 = Patient.builder()
                .id(3L)
                .fullName("Active 2")
                .email("a2@example.com")
                .active(true)
                .build();

        when(patientRepository.findAll())
                .thenReturn(List.of(active1, inactive, active2));

        List<Patient> result = patientService.getActivePatients();


        assertThat(result)
                .hasSize(2)
                .extracting(Patient::getId)
                .containsExactlyInAnyOrder(1L, 3L);
    }
}
