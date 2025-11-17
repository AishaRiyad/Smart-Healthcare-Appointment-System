package com.smarthealth.smart_healthcare_appointment.service;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.AppointmentStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentService {
    Appointment bookAppointment(Long doctorId, Long patientId, LocalDateTime appointmentTime, String reason);

    Appointment cancelAppointment(Long appointmentId);

    Appointment completeAppointment(Long appointmentId);

    Optional<Appointment> getAppointmentById(Long appointmentId);

    List<Appointment> getAppointmentsForDoctor(Long doctorId);

    List<Appointment> getUpcomingAppointmentsForDoctor(Long doctorId, LocalDateTime now);

    List<Appointment> getAppointmentsForDoctorByStatus(Long doctorId, AppointmentStatus status);

    List<Appointment> getAppointmentsForPatient(Long patientId);
}
