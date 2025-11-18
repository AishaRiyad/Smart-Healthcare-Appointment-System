package com.smarthealth.smart_healthcare_appointment.nosql;

import org.springframework.data.annotation.Id;
import lombok.*;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "prescriptions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Prescription {
    @Id
    private String id;

    @Field("patient_id")
    private Long patientId;

    @Field("patient_name")
    private String patientName;

    @Field("doctor_id")
    private Long doctorId;

    @Field("doctor_name")
    private String doctorName;

    @Field("appointment_id")
    private Long appointmentId;

    @Field("medicines")
    private List<String> medicines;

    @Field("notes")
    private String notes;

    @Field("created_at")
    private LocalDateTime createdAt;

    public void initializeTimestampsIfNeeded() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }


}
