package com.smarthealth.smart_healthcare_appointment.controller;


import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.service.PatientService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private static final Logger logger = LoggerFactory.getLogger(PatientController.class);
    private final PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @PostMapping
    public ResponseEntity<Patient> createPatient(@Valid @RequestBody Patient patient) {
        logger.info("Received request to create patient with email={}", patient.getEmail());
        Patient created = patientService.createPatient(patient);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }


    @PutMapping("/{id}")
    public ResponseEntity<Patient> updatePatient(@PathVariable("id") Long id,
                                                 @Valid @RequestBody Patient updated) {
        logger.info("Received request to update patient with id={}", id);
        Patient patient = patientService.updatePatient(id, updated);
        return ResponseEntity.ok(patient);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivatePatient(@PathVariable("id") Long id) {
        logger.info("Received request to deactivate patient with id={}", id);
        patientService.deactivatePatient(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Patient> getPatientById(@PathVariable("id") Long id) {
        logger.info("Received request to get patient with id={}", id);
        Patient patient = patientService.getPatientById(id);
        return ResponseEntity.ok(patient);
    }


    @GetMapping("/search")
    public ResponseEntity<Patient> getPatientByEmail(@RequestParam("email") String email) {
        logger.info("Received request to get patient by email={}", email);
        Patient patient = patientService.getPatientByEmail(email);
        return ResponseEntity.ok(patient);
    }

    @GetMapping
    public ResponseEntity<List<Patient>> getAllPatients() {
        logger.info("Received request to get all patients");
        List<Patient> patients = patientService.getAllPatients();
        return ResponseEntity.ok(patients);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Patient>> getActivePatients() {
        logger.info("Received request to get active patients");
        List<Patient> patients = patientService.getActivePatients();
        return ResponseEntity.ok(patients);
    }


}
