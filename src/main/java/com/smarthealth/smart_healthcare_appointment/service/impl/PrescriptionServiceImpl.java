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
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class PrescriptionServiceImpl implements PrescriptionService {
    private static final Logger logger = LoggerFactory.getLogger(PrescriptionServiceImpl.class);

    private final PrescriptionRepository prescriptionRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;
    private final AppointmentRepository appointmentRepository;

    public PrescriptionServiceImpl(PrescriptionRepository prescriptionRepository,
                                   DoctorRepository doctorRepository,
                                   PatientRepository patientRepository,
                                   AppointmentRepository appointmentRepository) {
        this.prescriptionRepository = prescriptionRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
        this.appointmentRepository = appointmentRepository;
    }

    @Override
    @Transactional
    public Prescription createPrescription(Long doctorId,
                                           Long patientId,
                                           Long appointmentId,
                                           List<String> medicines,
                                           String notes) {
        logger.info("Creating prescription: doctorId={}, patientId={}, appointmentId={}",
                doctorId, patientId, appointmentId);

        if (doctorId == null || patientId == null) {
            throw new IllegalArgumentException("doctorId and patientId are required.");
        }

        if (medicines == null || medicines.isEmpty()) {
            throw new IllegalArgumentException("At least one medicine is required.");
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

        Prescription prescription = Prescription.builder()
                .doctorId(doctor.getId())
                .doctorName(doctor.getFullName())
                .patientId(patient.getId())
                .patientName(patient.getFullName())
                .appointmentId(appointment != null ? appointment.getId() : null)
                .medicines(medicines)
                .notes(notes)
                .build();

        prescription.initializeTimestampsIfNeeded();

        Prescription saved = prescriptionRepository.save(prescription);
        logger.info("Prescription created with id={}", saved.getId());

        return saved;
    }

    @Override
    public Optional<Prescription> getById(String id) {
        logger.debug("Fetching prescription with id={}", id);
        return prescriptionRepository.findById(id);
    }

    @Override
    public List<Prescription> getByPatientId(Long patientId) {
        logger.debug("Fetching prescriptions for patientId={}", patientId);
        return prescriptionRepository.findByPatientId(patientId);
    }

    @Override
    public List<Prescription> getByDoctorId(Long doctorId) {
        logger.debug("Fetching prescriptions for doctorId={}", doctorId);
        return prescriptionRepository.findByDoctorId(doctorId);
    }

}
