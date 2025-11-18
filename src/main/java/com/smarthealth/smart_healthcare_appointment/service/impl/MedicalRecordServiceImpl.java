package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecord;
import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecordRepository;
import com.smarthealth.smart_healthcare_appointment.repository.AppointmentRepository;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
import com.smarthealth.smart_healthcare_appointment.service.MedicalRecordService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class MedicalRecordServiceImpl implements MedicalRecordService {
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordServiceImpl.class);

    private final MedicalRecordRepository medicalRecordRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public MedicalRecordServiceImpl(MedicalRecordRepository medicalRecordRepository,
                                    DoctorRepository doctorRepository,
                                    PatientRepository patientRepository,
                                    AppointmentRepository appointmentRepository) {
        this.medicalRecordRepository = medicalRecordRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public MedicalRecord createRecord(Long doctorId,
                                      Long patientId,
                                      Long appointmentId,
                                      String diagnosis,
                                      List<String> symptoms,
                                      List<String> medications,
                                      List<String> labResults,
                                      List<String> allergies,
                                      String notes) {

        logger.info("Creating medical record: doctorId={}, patientId={}, appointmentId={}",
                doctorId, patientId, appointmentId);

        if (doctorId == null || patientId == null) {
            throw new IllegalArgumentException("doctorId and patientId are required.");
        }
        if (diagnosis == null || diagnosis.isBlank()) {
            throw new IllegalArgumentException("Diagnosis is required.");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + doctorId));

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + patientId));

        Appointment appointment = null;
        if (appointmentId != null) {
            appointment = appointmentRepository.findById(appointmentId)
                    .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + appointmentId));

            if (!appointment.getDoctor().getId().equals(doctorId)
                    || !appointment.getPatient().getId().equals(patientId)) {
                throw new IllegalArgumentException(
                        "Appointment does not belong to the given doctor and patient.");
            }
        }

        MedicalRecord record = MedicalRecord.builder()
                .doctorId(doctor.getId())
                .doctorName(doctor.getFullName())
                .patientId(patient.getId())
                .patientName(patient.getFullName())
                .appointmentId(appointment != null ? appointment.getId() : null)
                .diagnosis(diagnosis)
                .symptoms(symptoms)
                .medications(medications)
                .labResults(labResults)
                .allergies(allergies)
                .notes(notes)
                .build();

        record.initializeTimestampsOnCreate();

        MedicalRecord saved = medicalRecordRepository.save(record);
        logger.info("Medical record created with id={}", saved.getId());

        return saved;
    }

    @Override
    public Optional<MedicalRecord> getById(String id) {
        logger.debug("Fetching medical record with id={}", id);
        return medicalRecordRepository.findById(id);
    }

    @Override
    public List<MedicalRecord> getByPatientId(Long patientId) {
        logger.debug("Fetching medical records for patientId={}", patientId);
        return medicalRecordRepository.findByPatientId(patientId);
    }

    @Override
    public List<MedicalRecord> getByDoctorId(Long doctorId) {
        logger.debug("Fetching medical records for doctorId={}", doctorId);
        return medicalRecordRepository.findByDoctorId(doctorId);
    }

}
