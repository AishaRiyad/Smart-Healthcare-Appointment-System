package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.AppointmentStatus;
import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.repository.AppointmentRepository;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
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
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class AppointmentServiceImplTest {
    @Mock
    private AppointmentRepository appointmentRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private AppointmentServiceImpl appointmentService;

    private Doctor doctor;
    private Patient patient;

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
    }

    @Test
    @DisplayName("bookAppointment: should create a new appointment when slot is free")
    void bookAppointment_success() {

        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        LocalDateTime appointmentTime = LocalDateTime.now().plusDays(1);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findByDoctorIdAndAppointmentTime(doctorId, appointmentTime))
                .thenReturn(Optional.empty());

        Appointment savedAppointment = Appointment.builder()
                .id(100L)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(appointmentTime)
                .status(AppointmentStatus.BOOKED)
                .reason("Regular checkup")
                .build();

        when(appointmentRepository.save(any(Appointment.class))).thenReturn(savedAppointment);


        Appointment result = appointmentService.bookAppointment(
                doctorId,
                patientId,
                appointmentTime,
                "Regular checkup"
        );


        assertThat(result.getId()).isEqualTo(100L);
        assertThat(result.getDoctor().getId()).isEqualTo(doctorId);
        assertThat(result.getPatient().getId()).isEqualTo(patientId);
        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.BOOKED);
        assertThat(result.getReason()).isEqualTo("Regular checkup");

        verify(doctorRepository, times(1)).findById(doctorId);
        verify(patientRepository, times(1)).findById(patientId);
        verify(appointmentRepository, times(1))
                .findByDoctorIdAndAppointmentTime(doctorId, appointmentTime);
        verify(appointmentRepository, times(1)).save(any(Appointment.class));
    }

    @Test
    @DisplayName("bookAppointment: should throw IllegalStateException when slot is already taken")
    void bookAppointment_doubleBookingThrows() {

        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        LocalDateTime appointmentTime = LocalDateTime.now().plusDays(1);

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        Appointment existing = Appointment.builder()
                .id(200L)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(appointmentTime)
                .status(AppointmentStatus.BOOKED)
                .build();

        when(appointmentRepository.findByDoctorIdAndAppointmentTime(doctorId, appointmentTime))
                .thenReturn(Optional.of(existing));


        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> appointmentService.bookAppointment(
                        doctorId,
                        patientId,
                        appointmentTime,
                        "Regular checkup"
                )
        );

        assertThat(ex.getMessage()).contains("Time slot already taken");

        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    @DisplayName("bookAppointment: should throw IllegalArgumentException when time is in the past")
    void bookAppointment_pastTimeThrows() {

        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        LocalDateTime pastTime = LocalDateTime.now().minusHours(1);


        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> appointmentService.bookAppointment(
                        doctorId,
                        patientId,
                        pastTime,
                        "Old appointment"
                )
        );

        assertThat(ex.getMessage()).contains("present or future");
        verifyNoInteractions(appointmentRepository);
    }

    @Test
    @DisplayName("cancelAppointment: should update status to CANCELLED when appointment is BOOKED")
    void cancelAppointment_success() {

        Long appointmentId = 300L;
        Appointment appointment = Appointment.builder()
                .id(appointmentId)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.BOOKED)
                .reason("Checkup")
                .build();

        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        Appointment result = appointmentService.cancelAppointment(appointmentId);


        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);

        ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).save(captor.capture());
        Appointment saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.CANCELLED);
    }

    @Test
    @DisplayName("cancelAppointment: should throw IllegalStateException when status is not BOOKED")
    void cancelAppointment_invalidStatusThrows() {

        Long appointmentId = 400L;
        Appointment appointment = Appointment.builder()
                .id(appointmentId)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.COMPLETED)
                .reason("Done")
                .build();

        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));


        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> appointmentService.cancelAppointment(appointmentId)
        );

        assertThat(ex.getMessage()).contains("Only appointments in BOOKED status");
        verify(appointmentRepository, never()).save(any(Appointment.class));
    }

    @Test
    @DisplayName("completeAppointment: should update status to COMPLETED when appointment is BOOKED")
    void completeAppointment_success() {

        Long appointmentId = 500L;
        Appointment appointment = Appointment.builder()
                .id(appointmentId)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.BOOKED)
                .reason("Checkup")
                .build();

        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));

        when(appointmentRepository.save(any(Appointment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));


        Appointment result = appointmentService.completeAppointment(appointmentId);


        assertThat(result.getStatus()).isEqualTo(AppointmentStatus.COMPLETED);

        ArgumentCaptor<Appointment> captor = ArgumentCaptor.forClass(Appointment.class);
        verify(appointmentRepository).save(captor.capture());
        Appointment saved = captor.getValue();
        assertThat(saved.getStatus()).isEqualTo(AppointmentStatus.COMPLETED);
    }

    @Test
    @DisplayName("getAppointmentById: should return Optional with appointment when found")
    void getAppointmentById_found() {

        Long appointmentId = 600L;
        Appointment appointment = Appointment.builder()
                .id(appointmentId)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(1))
                .status(AppointmentStatus.BOOKED)
                .build();

        when(appointmentRepository.findById(appointmentId))
                .thenReturn(Optional.of(appointment));


        var result = appointmentService.getAppointmentById(appointmentId);


        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo(appointmentId);
    }
}
