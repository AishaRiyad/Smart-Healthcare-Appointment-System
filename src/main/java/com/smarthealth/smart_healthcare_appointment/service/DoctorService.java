package com.smarthealth.smart_healthcare_appointment.service;

import com.smarthealth.smart_healthcare_appointment.model.Doctor;

import java.util.List;

public interface DoctorService {
    Doctor createDoctor(Doctor doctor);

    Doctor updateDoctor(Long doctorId, Doctor updated);

    void deactivateDoctor(Long doctorId);

    Doctor getDoctorById(Long doctorId);

    List<Doctor> getAllDoctors();

    List<Doctor> getActiveDoctors();

    List<Doctor> searchBySpecialty(String specialty);

}
