package com.smarthealth.smart_healthcare_appointment.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDateTime;

public record BookAppointmentRequest(@NotNull(message = "Doctor id is required")
                                     Long doctorId,

                                     @NotNull(message = "Patient id is required")
                                     Long patientId,

                                     @NotNull(message = "Appointment time is required")
                                     @FutureOrPresent(message = "Appointment time must be now or in the future")
                                     LocalDateTime appointmentTime,

                                     @Size(max = 255, message = "Reason must be at most 255 characters")
                                     String reason) {
}
