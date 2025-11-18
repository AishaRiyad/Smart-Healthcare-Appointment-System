package com.smarthealth.smart_healthcare_appointment.controller;

import com.smarthealth.smart_healthcare_appointment.dto.CreatePrescriptionRequest;
import com.smarthealth.smart_healthcare_appointment.dto.PrescriptionResponse;
import com.smarthealth.smart_healthcare_appointment.nosql.Prescription;
import com.smarthealth.smart_healthcare_appointment.service.PrescriptionService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/prescriptions")
public class PrescriptionController {
    private static final Logger logger = LoggerFactory.getLogger(PrescriptionController.class);
    private final PrescriptionService prescriptionService;

    public PrescriptionController(PrescriptionService prescriptionService) {
        this.prescriptionService = prescriptionService;
    }

    @PostMapping
    public ResponseEntity<PrescriptionResponse> createPrescription(
            @Valid @RequestBody CreatePrescriptionRequest request
    ) {
        logger.info("Received request to create prescription: doctorId={}, patientId={}, appointmentId={}",
                request.doctorId(), request.patientId(), request.appointmentId());

        Prescription saved = prescriptionService.createPrescription(
                request.doctorId(),
                request.patientId(),
                request.appointmentId(),
                request.medicines(),
                request.notes()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<PrescriptionResponse> getPrescriptionById(@PathVariable("id") String id) {
        logger.info("Received request to get prescription with id={}", id);

        return prescriptionService.getById(id)
                .map(p -> ResponseEntity.ok(toResponse(p)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<PrescriptionResponse>> getPrescriptionsForPatient(
            @PathVariable("patientId") Long patientId
    ) {
        logger.info("Received request to get prescriptions for patientId={}", patientId);

        List<PrescriptionResponse> responses = prescriptionService.getByPatientId(patientId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<PrescriptionResponse>> getPrescriptionsForDoctor(
            @PathVariable("doctorId") Long doctorId
    ) {
        logger.info("Received request to get prescriptions for doctorId={}", doctorId);

        List<PrescriptionResponse> responses = prescriptionService.getByDoctorId(doctorId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    private PrescriptionResponse toResponse(Prescription prescription) {
        return new PrescriptionResponse(
                prescription.getId(),
                prescription.getDoctorId(),
                prescription.getDoctorName(),
                prescription.getPatientId(),
                prescription.getPatientName(),
                prescription.getAppointmentId(),
                prescription.getMedicines(),
                prescription.getNotes(),
                prescription.getCreatedAt()
        );
    }


}
