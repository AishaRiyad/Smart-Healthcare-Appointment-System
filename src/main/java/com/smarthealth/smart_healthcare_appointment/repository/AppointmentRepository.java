package com.smarthealth.smart_healthcare_appointment.repository;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.AppointmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface AppointmentRepository extends JpaRepository<Appointment, Long> {
    Optional<Appointment> findByDoctorIdAndAppointmentTime(Long doctorId, LocalDateTime appointmentTime);

    List<Appointment> findByDoctorId(Long doctorId);

    List<Appointment> findByPatientId(Long patientId);

    List<Appointment> findByDoctorIdAndAppointmentTimeAfter(Long doctorId, LocalDateTime now);

    List<Appointment> findByDoctorIdAndStatus(Long doctorId, AppointmentStatus status);
}
