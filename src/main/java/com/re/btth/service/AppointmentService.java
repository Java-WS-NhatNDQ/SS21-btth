package com.re.btth.service;

import com.re.btth.dto.request.AppointmentRequest;
import com.re.btth.dto.response.AppointmentResponse;
import com.re.btth.entity.Appointment;
import com.re.btth.entity.Doctor;
import com.re.btth.entity.Patient;
import com.re.btth.enums.AppointmentStatus;
import com.re.btth.exception.BadRequestException;
import com.re.btth.exception.ResourceNotFoundException;
import com.re.btth.repository.AppointmentRepository;
import com.re.btth.repository.DoctorRepository;
import com.re.btth.repository.PatientRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AppointmentService {

    private static final Logger log = LoggerFactory.getLogger(AppointmentService.class);

    private final AppointmentRepository appointmentRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;

    @Transactional
    public AppointmentResponse createAppointment(Long patientId, AppointmentRequest request) {
        Patient patient = patientRepository.findById(patientId)
                .orElseThrow(() -> new ResourceNotFoundException("Patient", patientId));
        Doctor doctor = doctorRepository.findById(request.getDoctorId())
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", request.getDoctorId()));

        boolean hasConflict = appointmentRepository
                .findByDoctorIdAndAppointmentDate(request.getDoctorId(), request.getAppointmentDate())
                .stream()
                .anyMatch(a -> a.getStatus() == AppointmentStatus.SCHEDULED
                        && a.getStartTime().equals(request.getStartTime()));

        if (hasConflict) {
            throw new BadRequestException("Time slot is already booked");
        }

        Appointment appointment = Appointment.builder()
                .patient(patient)
                .doctor(doctor)
                .appointmentDate(request.getAppointmentDate())
                .startTime(request.getStartTime())
                .endTime(request.getEndTime())
                .status(AppointmentStatus.SCHEDULED)
                .reason(request.getReason())
                .build();

        appointment = appointmentRepository.save(appointment);
        log.info("Appointment created: patient={}, doctor={}, date={}",
                patient.getUser().getUsername(), doctor.getUser().getUsername(), request.getAppointmentDate());
        return AppointmentResponse.fromAppointment(appointment);
    }

    public List<AppointmentResponse> getAppointmentsByDoctorAndDate(Long doctorId, LocalDate date) {
        return appointmentRepository.findByDoctorIdAndAppointmentDate(doctorId, date).stream()
                .map(AppointmentResponse::fromAppointment)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getAppointmentsByPatient(Long patientId) {
        return appointmentRepository.findByPatientId(patientId).stream()
                .map(AppointmentResponse::fromAppointment)
                .collect(Collectors.toList());
    }

    public List<AppointmentResponse> getAppointmentsByDoctor(Long doctorId) {
        return appointmentRepository.findByDoctorId(doctorId).stream()
                .map(AppointmentResponse::fromAppointment)
                .collect(Collectors.toList());
    }

    @Transactional
    public AppointmentResponse updateAppointmentStatus(Long id, AppointmentStatus status) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
        appointment.setStatus(status);
        appointment = appointmentRepository.save(appointment);
        log.info("Appointment {} status updated to {}", id, status);
        return AppointmentResponse.fromAppointment(appointment);
    }

    @Transactional
    public void cancelAppointment(Long id) {
        Appointment appointment = appointmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", id));
        appointment.setStatus(AppointmentStatus.CANCELLED);
        appointmentRepository.save(appointment);
        log.info("Appointment {} cancelled", id);
    }
}
