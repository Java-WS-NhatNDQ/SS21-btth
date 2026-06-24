package com.re.btth.service;

import com.re.btth.dto.request.PrescriptionRequest;
import com.re.btth.dto.response.PrescriptionResponse;
import com.re.btth.entity.*;
import com.re.btth.enums.AppointmentStatus;
import com.re.btth.exception.BadRequestException;
import com.re.btth.exception.ResourceNotFoundException;
import com.re.btth.repository.*;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PrescriptionService {

    private static final Logger log = LoggerFactory.getLogger(PrescriptionService.class);

    private final PrescriptionRepository prescriptionRepository;
    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final MedicineRepository medicineRepository;

    @Transactional
    public PrescriptionResponse createPrescription(Long doctorId, PrescriptionRequest request) {
        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", doctorId));
        Patient patient = patientRepository.findById(request.getPatientId())
                .orElseThrow(() -> new ResourceNotFoundException("Patient", request.getPatientId()));
        Appointment appointment = appointmentRepository.findById(request.getAppointmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Appointment", request.getAppointmentId()));

        if (!appointment.getDoctor().getId().equals(doctorId)) {
            throw new BadRequestException("This appointment does not belong to you");
        }

        Prescription prescription = Prescription.builder()
                .patient(patient)
                .doctor(doctor)
                .appointment(appointment)
                .diagnosis(request.getDiagnosis())
                .notes(request.getNotes())
                .build();

        List<PrescriptionMedicine> medicines = request.getMedicines().stream()
                .map(item -> {
                    Medicine medicine = medicineRepository.findById(item.getMedicineId())
                            .orElseThrow(() -> new ResourceNotFoundException("Medicine", item.getMedicineId()));

                    if (medicine.getQuantityInStock() < item.getQuantity()) {
                        throw new BadRequestException("Insufficient stock for medicine: " + medicine.getName());
                    }

                    medicine.setQuantityInStock(medicine.getQuantityInStock() - item.getQuantity());
                    medicineRepository.save(medicine);

                    return PrescriptionMedicine.builder()
                            .prescription(prescription)
                            .medicine(medicine)
                            .quantity(item.getQuantity())
                            .dosage(item.getDosage())
                            .instructions(item.getInstructions())
                            .build();
                })
                .collect(Collectors.toList());

        prescription.setPrescriptionMedicines(medicines);
        prescription = prescriptionRepository.save(prescription);

        appointment.setStatus(AppointmentStatus.COMPLETED);
        appointmentRepository.save(appointment);

        log.info("Prescription created for patient: {}, by doctor: {}",
                patient.getUser().getUsername(), doctor.getUser().getUsername());
        return PrescriptionResponse.fromPrescription(prescription);
    }

    public List<PrescriptionResponse> getPrescriptionsByPatient(Long patientId) {
        return prescriptionRepository.findByPatientId(patientId).stream()
                .map(PrescriptionResponse::fromPrescription)
                .collect(Collectors.toList());
    }

    public List<PrescriptionResponse> getPrescriptionsByDoctor(Long doctorId) {
        return prescriptionRepository.findByDoctorId(doctorId).stream()
                .map(PrescriptionResponse::fromPrescription)
                .collect(Collectors.toList());
    }

    public PrescriptionResponse getPrescriptionById(Long id) {
        Prescription prescription = prescriptionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Prescription", id));
        return PrescriptionResponse.fromPrescription(prescription);
    }
}
