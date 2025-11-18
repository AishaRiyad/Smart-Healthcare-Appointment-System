package com.smarthealth.smart_healthcare_appointment.controller;

import com.smarthealth.smart_healthcare_appointment.dto.CreateMedicalRecordRequest;
import com.smarthealth.smart_healthcare_appointment.dto.MedicalRecordResponse;
import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecord;
import com.smarthealth.smart_healthcare_appointment.service.MedicalRecordService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/records")
public class MedicalRecordController {
    private static final Logger logger = LoggerFactory.getLogger(MedicalRecordController.class);

    private final MedicalRecordService medicalRecordService;

    public MedicalRecordController(MedicalRecordService medicalRecordService) {
        this.medicalRecordService = medicalRecordService;
    }

    @PostMapping
    public ResponseEntity<MedicalRecordResponse> createRecord(
            @Valid @RequestBody CreateMedicalRecordRequest request
    ) {
        logger.info("Received request to create medical record: doctorId={}, patientId={}, appointmentId={}",
                request.doctorId(), request.patientId(), request.appointmentId());

        MedicalRecord saved = medicalRecordService.createRecord(
                request.doctorId(),
                request.patientId(),
                request.appointmentId(),
                request.diagnosis(),
                request.symptoms(),
                request.medications(),
                request.labResults(),
                request.allergies(),
                request.notes()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(saved));
    }

    @GetMapping("/{id}")
    public ResponseEntity<MedicalRecordResponse> getById(@PathVariable String id) {
        logger.info("Received request to get medical record with id={}", id);

        return medicalRecordService.getById(id)
                .map(record -> ResponseEntity.ok(toResponse(record)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<MedicalRecordResponse>> getByPatient(@PathVariable Long patientId) {
        logger.info("Received request to get medical records for patientId={}", patientId);

        List<MedicalRecordResponse> responses = medicalRecordService.getByPatientId(patientId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<MedicalRecordResponse>> getByDoctor(@PathVariable Long doctorId) {
        logger.info("Received request to get medical records for doctorId={}", doctorId);

        List<MedicalRecordResponse> responses = medicalRecordService.getByDoctorId(doctorId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    private MedicalRecordResponse toResponse(MedicalRecord record) {
        return new MedicalRecordResponse(
                record.getId(),
                record.getDoctorId(),
                record.getDoctorName(),
                record.getPatientId(),
                record.getPatientName(),
                record.getAppointmentId(),
                record.getDiagnosis(),
                record.getSymptoms(),
                record.getMedications(),
                record.getLabResults(),
                record.getAllergies(),
                record.getNotes(),
                record.getCreatedAt(),
                record.getUpdatedAt()
        );
    }
}
