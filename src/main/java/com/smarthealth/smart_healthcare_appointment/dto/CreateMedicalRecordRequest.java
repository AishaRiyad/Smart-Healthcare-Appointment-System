package com.smarthealth.smart_healthcare_appointment.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record CreateMedicalRecordRequest(@NotNull(message = "Doctor id is required")
                                         Long doctorId,

                                         @NotNull(message = "Patient id is required")
                                         Long patientId,

                                         Long appointmentId,

                                         @NotEmpty(message = "Diagnosis is required")
                                         @Size(max = 500, message = "Diagnosis must be at most 500 characters")
                                         String diagnosis,

                                         List<@Size(min = 1, max = 200, message = "Symptom text must be between 1 and 200 characters")
                                                 String> symptoms,

                                         List<@Size(min = 1, max = 200, message = "Medication text must be between 1 and 200 characters")
                                                 String> medications,

                                         List<@Size(min = 1, max = 200, message = "Lab result text must be between 1 and 200 characters")
                                                 String> labResults,

                                         List<@Size(min = 1, max = 200, message = "Allergy text must be between 1 and 200 characters")
                                                 String> allergies,

                                         @Size(max = 1000, message = "Notes must be at most 1000 characters")
                                         String notes) {
}
