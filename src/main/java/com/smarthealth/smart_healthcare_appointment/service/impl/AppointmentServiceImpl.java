package com.smarthealth.smart_healthcare_appointment.service.impl;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.model.AppointmentStatus;
import com.smarthealth.smart_healthcare_appointment.model.Doctor;
import com.smarthealth.smart_healthcare_appointment.model.Patient;
import com.smarthealth.smart_healthcare_appointment.repository.AppointmentRepository;
import com.smarthealth.smart_healthcare_appointment.repository.DoctorRepository;
import com.smarthealth.smart_healthcare_appointment.repository.PatientRepository;
import com.smarthealth.smart_healthcare_appointment.service.AppointmentService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AppointmentServiceImpl implements AppointmentService {
    private static final Logger logger = LoggerFactory.getLogger(AppointmentServiceImpl.class);

    private final AppointmentRepository appointmentRepository;
    private final DoctorRepository doctorRepository;
    private final PatientRepository patientRepository;

    public AppointmentServiceImpl(AppointmentRepository appointmentRepository, DoctorRepository doctorRepository, PatientRepository patientRepository) {
        this.appointmentRepository = appointmentRepository;
        this.doctorRepository = doctorRepository;
        this.patientRepository = patientRepository;
    }

    @Override
    public Appointment bookAppointment(Long doctorId, Long patientId, LocalDateTime appointmentTime, String reason) {
        logger.info("Attempting to book appointment: doctorId={}, patientId={}, time={}",
                doctorId, patientId, appointmentTime);

        if (doctorId == null || patientId == null) {
            throw new IllegalArgumentException("doctorId and patientId can't be null");
        }
        if (appointmentTime == null) {
            throw new IllegalArgumentException("Appointment time is required.");
        }
        if (appointmentTime.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Appointment time must be in the present or future.");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new IllegalArgumentException("Doctor not found with id: " + doctorId));

        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new IllegalArgumentException("Patient not found with id: " + patientId));

        Optional<Appointment> existingAppointment =
                appointmentRepository.findByDoctorIdAndAppointmentTime(doctorId, appointmentTime);

        if (existingAppointment.isPresent()) {
            logger.warn("Double booking attempt detected for doctorId={} at time={}", doctorId, appointmentTime);
            throw new IllegalStateException("Time slot already taken for this doctor.");
        }
        Appointment appointment = Appointment.builder()
                .doctor(doctor)
                .patient(patient)
                .appointmentTime(appointmentTime)
                .status(AppointmentStatus.BOOKED)
                .reason(reason)
                .build();

        Appointment saved = appointmentRepository.save(appointment);
        logger.info("Appointment booked successfully: id={}", saved.getId());

        return saved;
    }

    @Override
    public Appointment cancelAppointment(Long appointmentId) {
        logger.info("Cancelling appointment with id={}", appointmentId);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + appointmentId));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only appointments in BOOKED status can be cancelled.");
        }

        appointment.setStatus(AppointmentStatus.CANCELLED);
        Appointment updated = appointmentRepository.save(appointment);

        logger.info("Appointment cancelled successfully: id={}", appointmentId);
        return updated;
    }


    @Override
    public Appointment completeAppointment(Long appointmentId) {
        logger.info("Completing appointment with id={}", appointmentId);

        Appointment appointment = appointmentRepository.findById(appointmentId)
                .orElseThrow(() -> new IllegalArgumentException("Appointment not found with id: " + appointmentId));

        if (appointment.getStatus() != AppointmentStatus.BOOKED) {
            throw new IllegalStateException("Only appointments in BOOKED status can be completed.");
        }

        appointment.setStatus(AppointmentStatus.COMPLETED);
        Appointment updated = appointmentRepository.save(appointment);

        logger.info("Appointment completed successfully: id={}", appointmentId);
        return updated;
    }


    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public Optional<Appointment> getAppointmentById(Long appointmentId) {
        logger.debug("Fetching appointment with id={}", appointmentId);
        return appointmentRepository.findById(appointmentId);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Appointment> getAppointmentsForDoctor(Long doctorId) {
        logger.debug("Fetching all appointments for doctorId={}", doctorId);
        return appointmentRepository.findByDoctorId(doctorId);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Appointment> getUpcomingAppointmentsForDoctor(Long doctorId, LocalDateTime now) {
        if (now == null) {
            now = LocalDateTime.now();
        }
        logger.debug("Fetching upcoming appointments for doctorId={} after={}", doctorId, now);
        return appointmentRepository.findByDoctorIdAndAppointmentTimeAfter(doctorId, now);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Appointment> getAppointmentsForDoctorByStatus(Long doctorId, AppointmentStatus status) {
        logger.debug("Fetching appointments for doctorId={} with status={}", doctorId, status);
        return appointmentRepository.findByDoctorIdAndStatus(doctorId, status);
    }

    @Override
    @Transactional(Transactional.TxType.SUPPORTS)
    public List<Appointment> getAppointmentsForPatient(Long patientId) {
        logger.debug("Fetching appointments for patientId={}", patientId);
        return appointmentRepository.findByPatientId(patientId);
    }


}





