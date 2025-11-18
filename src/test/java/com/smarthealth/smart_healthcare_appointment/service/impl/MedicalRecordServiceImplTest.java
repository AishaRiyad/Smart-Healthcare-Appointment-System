package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecord;
import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecordRepository;
import com.smarthealth.smart_healthcare_appointment.repository.AppointmentRepository;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
public class MedicalRecordServiceImplTest {
    @Mock
    private MedicalRecordRepository medicalRecordRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private PatientRepository patientRepository;

    @Mock
    private AppointmentRepository appointmentRepository;

    @InjectMocks
    private MedicalRecordServiceImpl medicalRecordService;

    private Doctor doctor;
    private Patient patient;
    private Appointment appointment;

    private List<String> symptoms;
    private List<String> medications;
    private List<String> labResults;
    private List<String> allergies;

    @BeforeEach
    void setUp() {
        doctor = Doctor.builder()
                .id(1L)
                .fullName("Dr. John")
                .specialty("Neurology")
                .email("drjohn@example.com")
                .active(true)
                .build();

        patient = Patient.builder()
                .id(20L)
                .fullName("Alice")
                .email("alice@example.com")
                .phone("0591234567")
                .address("Nablus")
                .dateOfBirth(LocalDate.of(1999, 5, 10))
                .active(true)
                .build();

        appointment = Appointment.builder()
                .id(200L)
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(2))
                .build();

        symptoms = List.of("Headache", "Dizziness");
        medications = List.of("Paracetamol", "Ibuprofen");
        labResults = List.of("Blood Test: Normal", "X-Ray: Clear");
        allergies = List.of("Penicillin");
    }

    @Test
    @DisplayName("createRecord: should create medical record when data is valid and appointment matches doctor & patient")
    void createRecord_success_withAppointment() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        Long appointmentId = appointment.getId();
        String diagnosis = "Migraine";
        String notes = "Patient complains of headache";

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(appointment));

        MedicalRecord saved = MedicalRecord.builder()
                .id("record-1")
                .doctorId(doctorId)
                .doctorName(doctor.getFullName())
                .patientId(patientId)
                .patientName(patient.getFullName())
                .appointmentId(appointmentId)
                .diagnosis(diagnosis)
                .symptoms(symptoms)
                .medications(medications)
                .labResults(labResults)
                .allergies(allergies)
                .notes(notes)
                .createdAt(LocalDateTime.now())
                .build();

        when(medicalRecordRepository.save(any(MedicalRecord.class)))
                .thenReturn(saved);

        MedicalRecord result = medicalRecordService.createRecord(
                doctorId,
                patientId,
                appointmentId,
                diagnosis,
                symptoms,
                medications,
                labResults,
                allergies,
                notes
        );

        assertThat(result.getId()).isEqualTo("record-1");
        assertThat(result.getDoctorId()).isEqualTo(doctorId);
        assertThat(result.getPatientId()).isEqualTo(patientId);
        assertThat(result.getAppointmentId()).isEqualTo(appointmentId);
        assertThat(result.getDiagnosis()).isEqualTo(diagnosis);
        assertThat(result.getSymptoms()).containsExactlyElementsOf(symptoms);
        assertThat(result.getMedications()).containsExactlyElementsOf(medications);
        assertThat(result.getLabResults()).containsExactlyElementsOf(labResults);
        assertThat(result.getAllergies()).containsExactlyElementsOf(allergies);
        assertThat(result.getNotes()).isEqualTo(notes);
        assertThat(result.getCreatedAt()).isNotNull();

        verify(doctorRepository).findById(doctorId);
        verify(patientRepository).findById(patientId);
        verify(appointmentRepository).findById(appointmentId);
        verify(medicalRecordRepository).save(any(MedicalRecord.class));
    }

    @Test
    @DisplayName("createRecord: should create record without appointment when appointmentId is null")
    void createRecord_success_withoutAppointment() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        Long appointmentId = null;
        String diagnosis = "Flu";
        String notes = "Mild fever";

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));

        when(medicalRecordRepository.save(any(MedicalRecord.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        MedicalRecord result = medicalRecordService.createRecord(
                doctorId,
                patientId,
                appointmentId,
                diagnosis,
                symptoms,
                medications,
                labResults,
                allergies,
                notes
        );

        assertThat(result.getAppointmentId()).isNull();
        assertThat(result.getDoctorId()).isEqualTo(doctorId);
        assertThat(result.getPatientId()).isEqualTo(patientId);
        assertThat(result.getDiagnosis()).isEqualTo(diagnosis);
        assertThat(result.getSymptoms()).containsExactlyElementsOf(symptoms);
        assertThat(result.getMedications()).containsExactlyElementsOf(medications);

        verify(appointmentRepository, never()).findById(anyLong());
        verify(medicalRecordRepository).save(any(MedicalRecord.class));
    }

    @Test
    @DisplayName("createRecord: should throw IllegalArgumentException when doctorId is null")
    void createRecord_nullDoctorIdThrows() {
        Long doctorId = null;
        Long patientId = patient.getId();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        doctorId,
                        patientId,
                        appointment.getId(),
                        "Diagnosis",
                        symptoms,
                        medications,
                        labResults,
                        allergies,
                        "Notes"
                )
        );

        assertThat(ex.getMessage()).contains("doctorId and patientId are required");
        verifyNoInteractions(doctorRepository, patientRepository, medicalRecordRepository);
    }

    @Test
    @DisplayName("createRecord: should throw IllegalArgumentException when diagnosis is null or blank")
    void createRecord_blankDiagnosisThrows() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        doctorId,
                        patientId,
                        appointment.getId(),
                        "   ",
                        symptoms,
                        medications,
                        labResults,
                        allergies,
                        "Notes"
                )
        );

        assertThat(ex.getMessage()).contains("Diagnosis is required");
        verifyNoInteractions(medicalRecordRepository);
    }

    @Test
    @DisplayName("createRecord: should throw IllegalArgumentException when appointment does not belong to doctor & patient")
    void createRecord_appointmentMismatchThrows() {
        Long doctorId = doctor.getId();
        Long patientId = patient.getId();
        Long appointmentId = appointment.getId();
        String diagnosis = "Something";
        String notes = "notes";

        Doctor otherDoctor = Doctor.builder()
                .id(999L)
                .fullName("Other")
                .email("other@example.com")
                .active(true)
                .build();

        Appointment mismatchedAppointment = Appointment.builder()
                .id(appointmentId)
                .doctor(otherDoctor)
                .patient(patient)
                .appointmentTime(LocalDateTime.now().plusDays(3))
                .build();

        when(doctorRepository.findById(doctorId)).thenReturn(Optional.of(doctor));
        when(patientRepository.findById(patientId)).thenReturn(Optional.of(patient));
        when(appointmentRepository.findById(appointmentId)).thenReturn(Optional.of(mismatchedAppointment));

        IllegalArgumentException ex = assertThrows(
                IllegalArgumentException.class,
                () -> medicalRecordService.createRecord(
                        doctorId,
                        patientId,
                        appointmentId,
                        diagnosis,
                        symptoms,
                        medications,
                        labResults,
                        allergies,
                        notes
                )
        );

        assertThat(ex.getMessage()).contains("Appointment does not belong to the given doctor and patient");
        verify(medicalRecordRepository, never()).save(any(MedicalRecord.class));
    }

    @Test
    @DisplayName("getById: should delegate to repository")
    void getById_delegatesToRepo() {
        MedicalRecord record = MedicalRecord.builder()
                .id("record-1")
                .doctorId(doctor.getId())
                .patientId(patient.getId())
                .diagnosis("Test")
                .build();

        when(medicalRecordRepository.findById("record-1"))
                .thenReturn(Optional.of(record));

        Optional<MedicalRecord> result = medicalRecordService.getById("record-1");

        assertThat(result).isPresent();
        assertThat(result.get().getId()).isEqualTo("record-1");
        verify(medicalRecordRepository).findById("record-1");
    }

    @Test
    @DisplayName("getByPatientId: should delegate to repository")
    void getByPatientId_delegatesToRepo() {
        when(medicalRecordRepository.findByPatientId(20L))
                .thenReturn(List.of(
                        MedicalRecord.builder().id("r1").patientId(20L).build(),
                        MedicalRecord.builder().id("r2").patientId(20L).build()
                ));

        var result = medicalRecordService.getByPatientId(20L);

        assertThat(result).hasSize(2);
        verify(medicalRecordRepository).findByPatientId(20L);
    }

    @Test
    @DisplayName("getByDoctorId: should delegate to repository")
    void getByDoctorId_delegatesToRepo() {
        when(medicalRecordRepository.findByDoctorId(1L))
                .thenReturn(List.of(
                        MedicalRecord.builder().id("r1").doctorId(1L).build()
                ));

        var result = medicalRecordService.getByDoctorId(1L);

        assertThat(result).hasSize(1);
        verify(medicalRecordRepository).findByDoctorId(1L);
    }
}
