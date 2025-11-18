package com.smarthealth.smart_healthcare_appointment.dto;

import java.time.LocalDateTime;
import java.util.List;

public record PrescriptionResponse(String id,
                                   Long doctorId,
                                   String doctorName,
                                   Long patientId,
                                   String patientName,
                                   Long appointmentId,
                                   List<String> medicines,
                                   String notes,
                                   LocalDateTime createdAt) {
}
