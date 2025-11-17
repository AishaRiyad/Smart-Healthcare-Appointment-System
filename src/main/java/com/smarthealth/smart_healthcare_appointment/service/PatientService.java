package com.smarthealth.smart_healthcare_appointment.service;

import com.smarthealth.smart_healthcare_appointment.model.Patient;

import java.util.List;

public interface PatientService {
    Patient createPatient(Patient patient);

    Patient updatePatient(Long patientId, Patient updated);

    void deactivatePatient(Long patientId);

    Patient getPatientById(Long patientId);

    Patient getPatientByEmail(String email);

    List<Patient> getAllPatients();

    List<Patient> getActivePatients();
}
