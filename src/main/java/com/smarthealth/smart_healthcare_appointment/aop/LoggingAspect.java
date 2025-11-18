package com.smarthealth.smart_healthcare_appointment.aop;

import com.smarthealth.smart_healthcare_appointment.model.Appointment;
import com.smarthealth.smart_healthcare_appointment.nosql.MedicalRecord;
import com.smarthealth.smart_healthcare_appointment.nosql.Prescription;
import org.aspectj.lang.JoinPoint;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.AfterThrowing;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

@Aspect
@Component
public class LoggingAspect {

    private static final Logger logger = LoggerFactory.getLogger(LoggingAspect.class);


    @Pointcut("execution(* com.smarthealth.smart_healthcare_appointment.service.AppointmentService.bookAppointment(..))")
    public void bookAppointmentOperation() {
    }

    @Pointcut("execution(* com.smarthealth.smart_healthcare_appointment.service.AppointmentService.cancelAppointment(..))")
    public void cancelAppointmentOperation() {
    }

    @Pointcut("execution(* com.smarthealth.smart_healthcare_appointment.service.AppointmentService.completeAppointment(..))")
    public void completeAppointmentOperation() {
    }


    @AfterReturning(pointcut = "bookAppointmentOperation()", returning = "result")
    public void logAfterBooking(JoinPoint joinPoint, Object result) {
        if (result instanceof Appointment appointment) {
            logger.info("[AOP] Appointment BOOKED: id={}, doctorId={}, patientId={}, time={}",
                    appointment.getId(),
                    appointment.getDoctor().getId(),
                    appointment.getPatient().getId(),
                    appointment.getAppointmentTime());
        }
    }

    @AfterReturning(pointcut = "cancelAppointmentOperation()", returning = "result")
    public void logAfterCancellation(JoinPoint joinPoint, Object result) {
        if (result instanceof Appointment appointment) {
            logger.info("[AOP] Appointment CANCELLED: id={}, doctorId={}, patientId={}, time={}",
                    appointment.getId(),
                    appointment.getDoctor().getId(),
                    appointment.getPatient().getId(),
                    appointment.getAppointmentTime());
        }
    }

    @AfterReturning(pointcut = "completeAppointmentOperation()", returning = "result")
    public void logAfterCompletion(JoinPoint joinPoint, Object result) {
        if (result instanceof Appointment appointment) {
            logger.info("[AOP] Appointment COMPLETED: id={}, doctorId={}, patientId={}, time={}",
                    appointment.getId(),
                    appointment.getDoctor().getId(),
                    appointment.getPatient().getId(),
                    appointment.getAppointmentTime());
        }
    }

    @AfterThrowing(pointcut = "bookAppointmentOperation()", throwing = "ex")
    public void logBookingException(JoinPoint joinPoint, Throwable ex) {
        Object[] args = joinPoint.getArgs();

        Long doctorId = args.length > 0 && args[0] instanceof Long ? (Long) args[0] : null;
        Object timeArg = args.length > 2 ? args[2] : null;

        logger.warn("[AOP] Failed to BOOK appointment for doctorId={}, time={}. Reason: {}",
                doctorId,
                timeArg,
                ex.getMessage());
    }


    @Pointcut("execution(* com.smarthealth.smart_healthcare_appointment.service.PrescriptionService.createPrescription(..))")
    public void createPrescriptionOperation() {
    }

    @AfterReturning(pointcut = "createPrescriptionOperation()", returning = "result")
    public void logAfterCreatePrescription(JoinPoint joinPoint, Object result) {
        if (result instanceof Prescription prescription) {
            logger.info("[AOP] Prescription CREATED: id={}, doctorId={}, patientId={}, appointmentId={}, medicines={}",
                    prescription.getId(),
                    prescription.getDoctorId(),
                    prescription.getPatientId(),
                    prescription.getAppointmentId(),
                    prescription.getMedicines());
        }
    }

    @AfterThrowing(pointcut = "createPrescriptionOperation()", throwing = "ex")
    public void logPrescriptionException(JoinPoint joinPoint, Throwable ex) {
        Object[] args = joinPoint.getArgs();
        Long doctorId = args.length > 0 && args[0] instanceof Long ? (Long) args[0] : null;
        Long patientId = args.length > 1 && args[1] instanceof Long ? (Long) args[1] : null;
        Long appointmentId = args.length > 2 && args[2] instanceof Long ? (Long) args[2] : null;

        logger.warn("[AOP] Failed to CREATE prescription: doctorId={}, patientId={}, appointmentId={}. Reason: {}",
                doctorId, patientId, appointmentId, ex.getMessage());
    }


    @Pointcut("execution(* com.smarthealth.smart_healthcare_appointment.service.MedicalRecordService.createRecord(..))")
    public void createMedicalRecordOperation() {
    }

    @AfterReturning(pointcut = "createMedicalRecordOperation()", returning = "result")
    public void logAfterCreateMedicalRecord(JoinPoint joinPoint, Object result) {
        if (result instanceof MedicalRecord record) {
            logger.info("[AOP] MedicalRecord CREATED: id={}, doctorId={}, patientId={}, appointmentId={}, diagnosis={}",
                    record.getId(),
                    record.getDoctorId(),
                    record.getPatientId(),
                    record.getAppointmentId(),
                    record.getDiagnosis());
        }
    }

    @AfterThrowing(pointcut = "createMedicalRecordOperation()", throwing = "ex")
    public void logMedicalRecordException(JoinPoint joinPoint, Throwable ex) {
        Object[] args = joinPoint.getArgs();
        Long doctorId = args.length > 0 && args[0] instanceof Long ? (Long) args[0] : null;
        Long patientId = args.length > 1 && args[1] instanceof Long ? (Long) args[1] : null;
        Long appointmentId = args.length > 2 && args[2] instanceof Long ? (Long) args[2] : null;

        logger.warn("[AOP] Failed to CREATE medical record: doctorId={}, patientId={}, appointmentId={}. Reason: {}",
                doctorId, patientId, appointmentId, ex.getMessage());
    }
}
