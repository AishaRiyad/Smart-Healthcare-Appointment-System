package com.smarthealth.smart_healthcare_appointment.repository;

import com.smarthealth.smart_healthcare_appointment.model.Patient;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
    Optional<Patient> findByEmail(String email);

    boolean existsByEmail(String email);
}
