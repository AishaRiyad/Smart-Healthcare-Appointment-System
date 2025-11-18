package com.smarthealth.smart_healthcare_appointment.nosql;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;

import java.time.LocalDateTime;
import java.util.List;

@Document(collection = "medical_records")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MedicalRecord {
    @Id
    private String id;


    @Field("doctor_id")
    private Long doctorId;

    @Field("doctor_name")
    private String doctorName;


    @Field("patient_id")
    private Long patientId;

    @Field("patient_name")
    private String patientName;


    @Field("appointment_id")
    private Long appointmentId;


    @Field("diagnosis")
    private String diagnosis;

    @Field("symptoms")
    private List<String> symptoms;

    @Field("medications")
    private List<String> medications;

    @Field("lab_results")
    private List<String> labResults;

    @Field("allergies")
    private List<String> allergies;

    @Field("notes")
    private String notes;


    @Field("created_at")
    private LocalDateTime createdAt;

    @Field("updated_at")
    private LocalDateTime updatedAt;


    public void initializeTimestampsOnCreate() {
        LocalDateTime now = LocalDateTime.now();
        if (this.createdAt == null) {
            this.createdAt = now;
        }
        this.updatedAt = now;
    }

    public void updateTimestampOnModify() {
        this.updatedAt = LocalDateTime.now();
    }
}
