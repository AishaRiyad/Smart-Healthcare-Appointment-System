package com.smarthealth.smart_healthcare_appointment.service;

import com.smarthealth.smart_healthcare_appointment.nosql.Prescription;

import java.util.List;
import java.util.Optional;

public interface PrescriptionService {
    Prescription createPrescription(Long doctorId,
                                    Long patientId,
                                    Long appointmentId,
                                    List<String> medicines,
                                    String notes);

    Optional<Prescription> getById(String id);

    List<Prescription> getByPatientId(Long patientId);

    List<Prescription> getByDoctorId(Long doctorId);
}
