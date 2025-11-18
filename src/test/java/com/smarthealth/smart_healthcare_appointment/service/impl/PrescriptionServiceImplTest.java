package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.nosql.Prescription;
import com.smarthealth.smart_healthcare_appointment.nosql.PrescriptionRepository;
import com.smarthealth.smart_healthcare_appointment.repository.AppointmentRepository;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
import com.smarthealth.smart_healthcare_appointment.service.PrescriptionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;


@ExtendWith(MockitoExtension.class)
public class PrescriptionServiceImplTest {
    @Mock
    private PrescriptionRepository prescriptionRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private PrescriptionServiceImpl prescriptionService;

    private Doctor doctor;
    private Patient patient;
    private Appointment appointment;
    private List<String> medicines;

    @BeforeEach
    void setUp() {
        doctor = Doctor.builder()
                .id(1L)
                .fullName("Dr. Smith")
                .specialty("Cardiology")
                .email("drsmith@example.com")
                .active(true)
                .build();

        patient = Patient.builder()
                .id(10L)
                .fullName("John Doe")
                .email("john@example.com")
                .phone("0590000000")
                .address("Nablus")
                .dateOfBirth(LocalDate.of(2000, 1, 1))
                .active(true)
                .build();

        appointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(1))
                .build();

        medicines = List.of("Paracetamol 500mg", "Vitamin D 1000IU");
    }

    @Test
    @DisplayName("createPrescription: should create prescription when data is valid and appointment matches doctor & patient")
    void createPrescription_success_withAppointment() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        Long appointmentId = appointment.getId();
        String notes = "Take after meals";

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        Prescription saved = Prescription.builder()
                .id("presc-1")
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .patientId(patientId)
                .patientName(patient.getFullName())
                .appointmentId(appointmentId)
                .medicines(medicines)
                .notes(notes)
                .createdAt(LocalDateTime.now())
                .build();

        when(prescriptionRepository.save(any(Prescription.class)))
                .thenReturn(saved);

        Prescription result = prescriptionService.createPrescription(
                doctorId,
                patientId,
                appointmentId,
                medicines,
                notes
        );

        assertThat(result.getId()).isEqualTo("presc-1");
        assertThat(result.getDoctorId()).isEqualTo(doctorId);
        assertThat(result.getPatientId()).isEqualTo(patientId);
        assertThat(result.getAppointmentId()).isEqualTo(appointmentId);
        assertThat(result.getMedicines()).containsExactlyElementsOf(medicines);
        assertThat(result.getNotes()).isEqualTo(notes);
        assertThat(result.getCreatedAt()).isNotNull();

        verify(doctorRepository).findById(doctorId);
        verify(patientRepository).findById(patientId);
        verify(appointmentRepository).findById(appointmentId);
        verify(prescriptionRepository).save(any(Prescription.class));
    }

    @Test
    @DisplayName("createPrescription: should create prescription without appointment when appointmentId is null")
    void createPrescription_success_withoutAppointment() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        Long appointmentId = null;
        String notes = "No appointment linked";

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        when(prescriptionRepository.save(any(Prescription.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Prescription result = prescriptionService.createPrescription(
                doctorId,
                patientId,
                appointmentId,
                medicines,
                notes
        );

        assertThat(result.getAppointmentId()).isNull();
        assertThat(result.getDoctorId()).isEqualTo(doctorId);
        assertThat(result.getPatientId()).isEqualTo(patientId);
        assertThat(result.getMedicines()).containsExactlyElementsOf(medicines);

        verify(appointmentRepository, never()).findById(anyLong());
        verify(prescriptionRepository).save(any(Prescription.class));
    }

    @Test
    @DisplayName("createPrescription: should throw IllegalArgumentException when doctorId is null")
    void createPrescription_nullDoctorIdThrows() {
        Long doctorId = null;
        Long patientId = patient.getId();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        doctorId,
                        patientId,
                        appointment.getId(),
                        medicines,
                        "notes"
                )
        );

        assertThat(ex.getMessage()).contains("doctorId and patientId are required");
        verifyNoInteractions(doctorRepository, patientRepository, prescriptionRepository);
    }

    @Test
    @DisplayName("createPrescription: should throw IllegalArgumentException when medicines list is empty")
    void createPrescription_emptyMedicinesThrows() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        doctorId,
                        patientId,
                        appointment.getId(),
                        List.of(),
                        "notes"
                )
        );

        assertThat(ex.getMessage()).contains("At least one medicine is required");
        verifyNoInteractions(doctorRepository, patientRepository, prescriptionRepository);
    }

    @Test
    @DisplayName("createPrescription: should throw IllegalArgumentException when doctor not found")
    void createPrescription_doctorNotFoundThrows() {
        Long doctorId = 999L;
        Long patientId = patient.getId();

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.empty());

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        doctorId,
                        patientId,
                        appointment.getId(),
                        medicines,
                        "notes"
                )
        );

        assertThat(ex.getMessage()).contains("Doctor not found with id");
        verify(doctorRepository).findById(doctorId);
        verifyNoInteractions(patientRepository, prescriptionRepository);
    }

    @Test
    @DisplayName("createPrescription: should throw IllegalArgumentException when appointment does not belong to doctor & patient")
    void createPrescription_appointmentMismatchThrows() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        Long appointmentId = appointment.getId();

        Doctor otherDoctor = Doctor.builder()
                .id(2L)
                .fullName("Another Doctor")
                .email("another@example.com")
                .active(true)
                .build();

        Appointment mismatchedAppointment = Appointment.builder()
                .id(appointmentId)
                .doctor(otherDoctor) // دكتور مختلف
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(1))
                .build();

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(mismatchedAppointment));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> prescriptionService.createPrescription(
                        doctorId,
                        patientId,
                        appointmentId,
                        medicines,
                        "notes"
                )
        );

        assertThat(ex.getMessage()).contains("Appointment does not belong to the given doctor and patient");
        verify(prescriptionRepository, never()).save(any(Prescription.class));
    }

    @Test
    @DisplayName("getById: should delegate to repository")
    void getById_delegatesToRepo() {
        Prescription prescription = Prescription.builder()
                .id("presc-1")
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .medicines(medicines)
                .build();

        when(prescriptionRepository.findById("presc-1"))
                .thenReturn(Optional.of(prescription));

        Optional<Prescription> result = prescriptionService.getById("presc-1");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("presc-1");
        verify(prescriptionRepository).findById("presc-1");
    }

    @Test
    @DisplayName("getByPatientId: should delegate to repository")
    void getByPatientId_delegatesToRepo() {
        when(prescriptionRepository.findByPatientId(10L))
                .thenReturn(List.of(
                        Prescription.builder().id("p1").patientId(10L).build(),
                        Prescription.builder().id("p2").patientId(10L).build()
                ));

        var result = prescriptionService.getByPatientId(10L);

        assertThat(result).hasSize(2);
        verify(prescriptionRepository).findByPatientId(10L);
    }

    @Test
    @DisplayName("getByDoctorId: should delegate to repository")
    void getByDoctorId_delegatesToRepo() {
        when(prescriptionRepository.findByDoctorId(1L))
                .thenReturn(List.of(
                        Prescription.builder().id("p1").doctorId(1L).build()
                ));

        var result = prescriptionService.getByDoctorId(1L);

        assertThat(result).hasSize(1);
        verify(prescriptionRepository).findByDoctorId(1L);
    }
}
