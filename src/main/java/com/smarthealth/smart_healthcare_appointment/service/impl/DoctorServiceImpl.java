package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import com.smarthealth.smart_healthcare_appointment.service.DoctorService;
import jakarta.transaction.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class DoctorServiceImpl implements DoctorService {
    private static final Logger logger = LoggerFactory.getLogger(DoctorServiceImpl.class);
    private final DoctorRepository doctorRepository;

    public DoctorServiceImpl(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    @Override
    @CacheEvict(value = {"doctors", "activeDoctors", "doctorsBySpecialty"}, allEntries = true)
    public Doctor createDoctor(Doctor doctor) {
        logger.info("Creating new doctor with email={}", doctor.getEmail());
        if (doctor.getEmail() == null || doctor.getEmail().isBlank()) {
            throw new IllegalArgumentException("Doctor email is required.");
        }
        if (doctorRepository.existsByEmail(doctor.getEmail())) {
            throw new IllegalStateException("A doctor with this email already exists.");
        }
        doctor.setActive(true);
        Doctor saved = doctorRepository.save(doctor);
        logger.info("Doctor created successfully with id={}", saved.getId());
        return saved;
    }

    @Override
    @CacheEvict(value = {"doctors", "activeDoctors", "doctorsBySpecialty"}, allEntries = true)
    public Doctor updateDoctor(Long doctorId, Doctor updated) {
        logger.info("Updating doctor with id={}", doctorId);
        Doctor existing = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + doctorId));

        if (updated.getFullName() != null && !updated.getFullName().isBlank()) {
            existing.setFullName(updated.getFullName());
        }
        if (updated.getSpecialty() != null && !updated.getSpecialty().isBlank()) {
            existing.setSpecialty(updated.getSpecialty());
        }
        if (updated.getEmail() != null && !updated.getEmail().isBlank()
                && !updated.getEmail().equals(existing.getEmail())) {

            if (doctorRepository.existsByEmail(updated.getEmail())) {
                throw new IllegalStateException("Another doctor already exists with this email.");
            }
            existing.setEmail(updated.getEmail());
        }

        if (updated.getPhone() != null) {
            existing.setPhone(updated.getPhone());
        }

        if (updated.getBio() != null) {
            existing.setBio(updated.getBio());
        }

        Doctor saved = doctorRepository.save(existing);
        logger.info("Doctor updated successfully with id={}", saved.getId());
        return saved;
    }

    @Override
    @CacheEvict(value = {"doctors", "activeDoctors", "doctorsBySpecialty"}, allEntries = true)
    public void deactivateDoctor(Long doctorId) {
        logger.info("Deactivating doctor with id={}", doctorId);
        Doctor existing = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + doctorId));

        if (!existing.isActive()) {
            logger.warn("Doctor with id={} is already inactive.", doctorId);
            return;
        }
        existing.setActive(false);
        doctorRepository.save(existing);
        logger.info("Doctor deactivated successfully with id={}", doctorId);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    @Cacheable(value = "doctors", key = "#doctorId")
    public Doctor getDoctorById(Long doctorId) {
        logger.debug("Fetching doctor with id={} from database", doctorId);
        return doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + doctorId));
    }

    @Override
    public List<Doctor> getAllDoctors() {
        logger.debug("Fetching all doctors");
        return doctorRepository.findAll();
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    @Cacheable("activeDoctors")
    public List<Doctor> getActiveDoctors() {
        logger.debug("Fetching all active doctors from database");
        return doctorRepository.findAll()
                .stream()
                .filter(Doctor::isActive)
                .toList();
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    @Cacheable(value = "doctorsBySpecialty", key = "#specialty.toLowerCase()")
    public List<Doctor> searchBySpecialty(String specialty) {
        logger.debug("Searching doctors by specialty={} from database", specialty);
        if (specialty == null || specialty.isBlank()) {
            return List.of();
        }
        return doctorRepository.findBySpecialtyIgnoreCase(specialty);
    }
}
