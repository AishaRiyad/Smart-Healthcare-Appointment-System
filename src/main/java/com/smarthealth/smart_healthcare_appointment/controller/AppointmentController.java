package com.smarthealth.smart_healthcare_appointment.controller;


import com.smarthealth.smart_healthcare_appointment.dto.AppointmentResponse;
import com.smarthealth.smart_healthcare_appointment.dto.BookAppointmentRequest;
import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.AppointmentStatus;
import com.smarthealth.smart_healthcare_appointment.service.AppointmentService;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

@RestController
@RequestMapping("/api/appointments")
public class AppointmentController {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentController.class);

    private final AppointmentService appointmentService;

    public AppointmentController(AppointmentService appointmentService) {
        this.appointmentService = appointmentService;
    }

    @PostMapping
    public ResponseEntity<AppointmentResponse> bookAppointment(
            @Valid @RequestBody BookAppointmentRequest request
    ) {
        logger.info("Received request to book appointment: doctorId={}, patientId={}, time={}",
                request.doctorId(), request.patientId(), request.appointmentTime());

        Appointment saved = appointmentService.bookAppointment(
                request.doctorId(),
                request.patientId(),
                request.appointmentTime(),
                request.reason()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(toResponse(saved));
    }

    @PostMapping("/{id}/cancel")
    public ResponseEntity<AppointmentResponse> cancelAppointment(@PathVariable("id") Long appointmentId) {
        logger.info("Received request to cancel appointment id={}", appointmentId);
        Appointment updated = appointmentService.cancelAppointment(appointmentId);
        return ResponseEntity.ok(toResponse(updated));
    }

    @PostMapping("/{id}/complete")
    public ResponseEntity<AppointmentResponse> completeAppointment(@PathVariable("id") Long appointmentId) {
        logger.info("Received request to complete appointment id={}", appointmentId);
        Appointment updated = appointmentService.completeAppointment(appointmentId);
        return ResponseEntity.ok(toResponse(updated));
    }

    @GetMapping("/{id}")
    public ResponseEntity<AppointmentResponse> getAppointmentById(@PathVariable("id") Long appointmentId) {
        logger.info("Received request to get appointment id={}", appointmentId);

        return appointmentService.getAppointmentById(appointmentId)
                .map(appointment -> ResponseEntity.ok(toResponse(appointment)))
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    @GetMapping("/doctor/{doctorId}")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsForDoctor(@PathVariable Long doctorId) {
        logger.info("Received request to get all appointments for doctorId={}", doctorId);
        List<AppointmentResponse> responses = appointmentService.getAppointmentsForDoctor(doctorId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }


    @GetMapping("/doctor/{doctorId}/upcoming")
    public ResponseEntity<List<AppointmentResponse>> getUpcomingAppointmentsForDoctor(
            @PathVariable Long doctorId
    ) {
        LocalDateTime now = LocalDateTime.now();
        logger.info("Received request to get upcoming appointments for doctorId={} after={}", doctorId, now);

        List<AppointmentResponse> responses = appointmentService
                .getUpcomingAppointmentsForDoctor(doctorId, now)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }


    @GetMapping("/doctor/{doctorId}/status")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsForDoctorByStatus(
            @PathVariable Long doctorId,
            @RequestParam("status") AppointmentStatus status
    ) {
        logger.info("Received request to get appointments for doctorId={} with status={}", doctorId, status);
        List<AppointmentResponse> responses = appointmentService
                .getAppointmentsForDoctorByStatus(doctorId, status)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    @GetMapping("/patient/{patientId}")
    public ResponseEntity<List<AppointmentResponse>> getAppointmentsForPatient(@PathVariable Long patientId) {
        logger.info("Received request to get appointments for patientId={}", patientId);
        List<AppointmentResponse> responses = appointmentService
                .getAppointmentsForPatient(patientId)
                .stream()
                .map(this::toResponse)
                .toList();

        return ResponseEntity.ok(responses);
    }

    private AppointmentResponse toResponse(Appointment appointment) {
        return new AppointmentResponse(
                appointment.getId(),
                appointment.getDoctor().getId(),
                appointment.getDoctor().getFullName(),
                appointment.getPatient().getId(),
                appointment.getPatient().getFullName(),
                appointment.getAppointmentTime(),
                appointment.getStatus(),
                appointment.getReason(),
                appointment.getCreatedAt()
        );
    }


}
