package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DoctorServiceImplTest {
    @Mock
    private DoctorRepository doctorRepository;

    @InjectMocks
    private DoctorServiceImpl doctorService;

    private Doctor existingDoctor;

    @BeforeEach
    void setUp() {
        existingDoctor = Doctor.builder()
                .id(1L)
                .fullName("Dr. Emily")
                .specialty("Cardiology")
                .email("emily@example.com")
                .phone("0590000000")
                .bio("Experienced Cardiologist")
                .active(true)
                .build();
    }

    @Test
    @DisplayName("createDoctor: should create doctor when email is valid and not used")
    void createDoctor_success() {

        Doctor newDoctor = Doctor.builder()
                .fullName("Dr. John")
                .specialty("Dermatology")
                .email("john@example.com")
                .phone("0591111111")
                .bio("Skin specialist")
                .build();

        when(doctorRepository.existsByEmail("john@example.com")).thenReturn(false);

        Doctor saved = Doctor.builder()
                .id(10L)
                .fullName(newDoctor.getFullName())
                .specialty(newDoctor.getSpecialty())
                .email(newDoctor.getEmail())
                .phone(newDoctor.getPhone())
                .bio(newDoctor.getBio())
                .active(true)
                .build();

        when(doctorRepository.save(any(Doctor.class))).thenReturn(saved);


        Doctor result = doctorService.createDoctor(newDoctor);


        assertThat(result.getId()).isEqualTo(10L);
        assertThat(result.isActive()).isTrue();
        assertThat(result.getEmail()).isEqualTo("john@example.com");

        verify(doctorRepository, times(1)).existsByEmail("john@example.com");
        verify(doctorRepository, times(1)).save(any(Doctor.class));
    }

    @Test
    @DisplayName("createDoctor: should throw IllegalArgumentException when email is null")
    void createDoctor_missingEmailThrows() {

        Doctor newDoctor = Doctor.builder()
                .fullName("Dr. Without Email")
                .specialty("Neurology")
                .email(null)
                .build();


        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.createDoctor(newDoctor)
        );

        assertThat(ex.getMessage()).contains("Doctor email is required");
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    @DisplayName("createDoctor: should throw IllegalStateException when email already exists")
    void createDoctor_duplicateEmailThrows() {

        Doctor newDoctor = Doctor.builder()
                .fullName("Dr. Emily Clone")
                .specialty("Cardiology")
                .email("emily@example.com")
                .build();

        when(doctorRepository.existsByEmail("emily@example.com")).thenReturn(true);


        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> doctorService.createDoctor(newDoctor)
        );

        assertThat(ex.getMessage()).contains("already exists");
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    @DisplayName("updateDoctor: should update fields and handle email change when unique")
    void updateDoctor_success() {

        Long doctorId = 1L;

        Doctor updated = Doctor.builder()
                .fullName("Dr. Emily Updated")
                .specialty("Neurology")
                .email("emily.new@example.com")
                .phone("0592222222")
                .bio("Updated bio")
                .build();

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(existingDoctor));
        when(doctorRepository.existsByEmail("emily.new@example.com")).thenReturn(false);
        when(doctorRepository.save(any(Doctor.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        Doctor result = doctorService.updateDoctor(doctorId, updated);


        assertThat(result.getFullName()).isEqualTo("Dr. Emily Updated");
        assertThat(result.getSpecialty()).isEqualTo("Neurology");
        assertThat(result.getEmail()).isEqualTo("emily.new@example.com");
        assertThat(result.getPhone()).isEqualTo("0592222222");
        assertThat(result.getBio()).isEqualTo("Updated bio");

        verify(doctorRepository).findById(doctorId);
        verify(doctorRepository).existsByEmail("emily.new@example.com");
        verify(doctorRepository).save(any(Doctor.class));
    }

    @Test
    @DisplayName("updateDoctor: should throw IllegalStateException when new email already used by another doctor")
    void updateDoctor_duplicateEmailThrows() {

        Long doctorId = 1L;

        Doctor updated = Doctor.builder()
                .email("someoneelse@example.com")
                .build();

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(existingDoctor));
        when(doctorRepository.existsByEmail("someoneelse@example.com")).thenReturn(true);


        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> doctorService.updateDoctor(doctorId, updated)
        );

        assertThat(ex.getMessage()).contains("Another doctor already exists with this email");
        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    @DisplayName("deactivateDoctor: should set active to false when doctor is active")
    void deactivateDoctor_success() {

        Long doctorId = 1L;
        existingDoctor.setActive(true);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(existingDoctor));


        doctorService.deactivateDoctor(doctorId);


        assertThat(existingDoctor.isActive()).isFalse();
        verify(doctorRepository).save(existingDoctor);
    }

    @Test
    @DisplayName("deactivateDoctor: should do nothing when doctor already inactive")
    void deactivateDoctor_alreadyInactive() {

        Long doctorId = 1L;
        existingDoctor.setActive(false);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(existingDoctor));


        doctorService.deactivateDoctor(doctorId);


        verify(doctorRepository, never()).save(any(Doctor.class));
    }

    @Test
    @DisplayName("getDoctorById: should return doctor when exists")
    void getDoctorById_found() {

        Long doctorId = 1L;
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(existingDoctor));


        Doctor result = doctorService.getDoctorById(doctorId);


        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(doctorId);
        assertThat(result.getEmail()).isEqualTo("emily@example.com");
    }

    @Test
    @DisplayName("getDoctorById: should throw IllegalArgumentException when not found")
    void getDoctorById_notFoundThrows() {

        Long doctorId = 99L;
        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());


        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> doctorService.getDoctorById(doctorId)
        );

        assertThat(ex.getMessage()).contains("Doctor not found with id");
    }

    @Test
    @DisplayName("getActiveDoctors: should return only doctors with active=true")
    void getActiveDoctors_filtersCorrectly() {

        Doctor active1 = Doctor.builder()
                .id(1L)
                .fullName("Active 1")
                .email("a1@example.com")
                .active(true)
                .build();

        Doctor inactive = Doctor.builder()
                .id(2L)
                .fullName("Inactive")
                .email("inactive@example.com")
                .active(false)
                .build();

        Doctor active2 = Doctor.builder()
                .id(3L)
                .fullName("Active 2")
                .email("a2@example.com")
                .active(true)
                .build();

        when(doctorRepository.findAll())
                .thenReturn(List.of(active1, inactive, active2));


        List<Doctor> result = doctorService.getActiveDoctors();


        assertThat(result)
                .hasSize(2)
                .extracting(Doctor::getId)
                .containsExactlyInAnyOrder(1L, 3L);
    }

    @Test
    @DisplayName("searchBySpecialty: should call repository and return doctors when specialty is not blank")
    void searchBySpecialty_success() {

        String specialty = "Cardiology";

        Doctor d1 = Doctor.builder()
                .id(1L)
                .fullName("Dr. A")
                .specialty("Cardiology")
                .email("a@example.com")
                .active(true)
                .build();

        Doctor d2 = Doctor.builder()
                .id(2L)
                .fullName("Dr. B")
                .specialty("Cardiology")
                .email("b@example.com")
                .active(true)
                .build();


        when(doctorRepository.findBySpecialtyIgnoreCase(specialty))
                .thenReturn(List.of(d1, d2));

        List<Doctor> result = doctorService.searchBySpecialty(specialty);

        assertThat(result).hasSize(2);
        verify(doctorRepository, times(1))
                .findBySpecialtyIgnoreCase(specialty);
    }


    @Test
    @DisplayName("searchBySpecialty: should return empty list when specialty is null or blank")
    void searchBySpecialty_nullOrBlankReturnsEmpty() {

        List<Doctor> nullResult = doctorService.searchBySpecialty(null);
        List<Doctor> blankResult = doctorService.searchBySpecialty("   ");


        assertThat(nullResult).isEmpty();
        assertThat(blankResult).isEmpty();
        verify(doctorRepository, never()).findBySpecialtyIgnoreCase(anyString());
    }
}
