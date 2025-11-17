package com.smarthealth.smart_healthcare_appointment.controller;


import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.service.DoctorService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {
    private static final Logger logger = LoggerFactory.getLogger(DoctorController.class);
    private final DoctorService doctorService;

    public DoctorController(DoctorService doctorService) {
        this.doctorService = doctorService;
    }

    @PostMapping
    public ResponseEntity<Doctor> createDoctor(@Valid @RequestBody Doctor doctor) {
        logger.info("Received request to create doctor with email={}", doctor.getEmail());
        Doctor created = doctorService.createDoctor(doctor);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Doctor> updateDoctor(@PathVariable("id") Long id,
                                               @Valid @RequestBody Doctor updated) {
        logger.info("Received request to update doctor with id={}", id);
        Doctor doctor = doctorService.updateDoctor(id, updated);
        return ResponseEntity.ok(doctor);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deactivateDoctor(@PathVariable("id") Long id) {
        logger.info("Received request to deactivate doctor with id={}", id);
        doctorService.deactivateDoctor(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}")
    public ResponseEntity<Doctor> getDoctorById(@PathVariable("id") Long id) {
        logger.info("Received request to get doctor with id={}", id);
        Doctor doctor = doctorService.getDoctorById(id);
        return ResponseEntity.ok(doctor);
    }

    @GetMapping
    public ResponseEntity<List<Doctor>> getAllDoctors() {
        logger.info("Received request to get all doctors");
        List<Doctor> doctors = doctorService.getAllDoctors();
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/active")
    public ResponseEntity<List<Doctor>> getActiveDoctors() {
        logger.info("Received request to get active doctors");
        List<Doctor> doctors = doctorService.getActiveDoctors();
        return ResponseEntity.ok(doctors);
    }

    @GetMapping("/search")
    public ResponseEntity<List<Doctor>> searchBySpecialty(@RequestParam("specialty") String specialty) {
        logger.info("Received request to search doctors by specialty={}", specialty);
        List<Doctor> doctors = doctorService.searchBySpecialty(specialty);
        return ResponseEntity.ok(doctors);
    }

}
