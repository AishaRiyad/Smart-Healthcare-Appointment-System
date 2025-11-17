package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
import com.smarthealth.smart_healthcare_appointment.service.PatientService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;


@Service
@Transactional
public class PatientServiceImpl implements PatientService {
    private static final Logger logger = LoggerFactory.getLogger(PatientServiceImpl.class);
    private final PatientRepository patientRepository;

    public PatientServiceImpl(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    @Override
    public Patient createPatient(Patient patient) {
        logger.info("Creating new patient with email={}", patient.getEmail());
        if (patient.getEmail() == null || patient.getEmail().isBlank()) {
            throw new IllegalArgumentException("Patient email is required.");
        }
        if (patientRepository.existsByEmail(patient.getEmail())) {
            throw new IllegalStateException("A patient with this email already exists.");
        }
        if (patient.getFullName() == null || patient.getFullName().isBlank()) {
            throw new IllegalArgumentException("Patient full name is required.");
        }
        patient.setActive(true);

        Patient saved = patientRepository.save(patient);
        logger.info("Patient created successfully with id={}", saved.getId());
        return saved;
    }

    @Override
    public Patient updatePatient(Long patientId, Patient updated) {
        logger.info("Updating patient with id={}", patientId);
        Patient existing = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + patientId));

        if (updated.getFullName() != null && !updated.getFullName().isBlank()) {
            existing.setFullName(updated.getFullName());
        }
        if (updated.getEmail() != null && !updated.getEmail().isBlank()
                && !updated.getEmail().equals(existing.getEmail())) {

            if (patientRepository.existsByEmail(updated.getEmail())) {
                throw new IllegalStateException("Another patient already exists with this email.");
            }
            existing.setEmail(updated.getEmail());
        }

        if (updated.getPhone() != null) {
            existing.setPhone(updated.getPhone());
        }

        if (updated.getAddress() != null) {
            existing.setAddress(updated.getAddress());
        }

        if (updated.getDateOfBirth() != null) {
            existing.setDateOfBirth(updated.getDateOfBirth());
        }

        Patient saved = patientRepository.save(existing);
        logger.info("Patient updated successfully with id={}", saved.getId());
        return saved;
    }

    @Override
    public void deactivatePatient(Long patientId) {
        logger.info("Deactivating patient with id={}", patientId);
        Patient existing = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + patientId));

        if (!existing.isActive()) {
            logger.warn("Patient with id={} is already inactive.", patientId);
            return;
        }
        existing.setActive(false);
        patientRepository.save(existing);
        logger.info("Patient deactivated successfully with id={}", patientId);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public Patient getPatientById(Long patientId) {
        logger.debug("Fetching patient with id={}", patientId);
        return patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + patientId));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public Patient getPatientByEmail(String email) {
        logger.debug("Fetching patient with email={}", email);
        return patientRepository.findByEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with email: " + email));
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Patient> getAllPatients() {
        logger.debug("Fetching all patients");
        return patientRepository.findAll();
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Patient> getActivePatients() {
        logger.debug("Fetching all active patients");
        return patientRepository.findAll()
                .stream()
                .filter(Patient::isActive)
                .toList();
    }


}
