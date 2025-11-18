package com.smarthealth.smart_healthcare_appointment.dto;

import java.time.LocalDateTime;
import java.util.List;

public record MedicalRecordResponse(String id,
                                    Long doctorId,
                                    String doctorName,
                                    Long patientId,
                                    String patientName,
                                    Long appointmentId,
                                    String diagnosis,
                                    List<String> symptoms,
                                    List<String> medications,
                                    List<String> labResults,
                                    List<String> allergies,
                                    String notes,
                                    LocalDateTime createdAt,
                                    LocalDateTime updatedAt) {
}
