package com.smarthealth.smart_healthcare_appointment.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreatePrescriptionRequest(@NotNull(message = "Doctor id is required")
                                        Long doctorId,
                                        @NotNull(message = "Patient id is required")
                                        Long patientId,
                                        Long appointmentId,
                                        @NotEmpty(message = "At least one medicine is required")
                                        List<@Size(min = 1, max = 200, message = "Medicine name must be between 1 and 200 characters")
                                                String> medicines,
                                        @Size(max = 1000, message = "Notes must be at most 1000 characters")
                                        String notes) {
}
