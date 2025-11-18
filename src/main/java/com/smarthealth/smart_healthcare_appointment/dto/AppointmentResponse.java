package com.smarthealth.smart_healthcare_appointment.dto;

import com.smarthealth.smart_healthcare_appointment.model.AppointmentStatus;

import java.time.LocalDateTime;

public record AppointmentResponse(Long id,
                                  Long doctorId,
                                  String doctorName,
                                  Long patientId,
                                  String patientName,
                                  LocalDateTime appointmentTime,
                                  AppointmentStatus status,
                                  String reason,
                                  LocalDateTime createdAt) {

}
