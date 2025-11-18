package com.smarthealth.smart_healthcare_appointment.service;

import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecord;

import java.util.Optional;

public interface MedicalRecordService {
    MedicalRecord createRecord(Long doctorId,
                               Long patientId,
                               Long appointmentId,
                               String diagnosis,
                               java.util.List<String> symptoms,
                               java.util.List<String> medications,
                               java.util.List<String> labResults,
                               java.util.List<String> allergies,
                               String notes);

    Optional<MedicalRecord> getById(String id);

    java.util.List<MedicalRecord> getByPatientId(Long patientId);

    java.util.List<MedicalRecord> getByDoctorId(Long doctorId);
}
