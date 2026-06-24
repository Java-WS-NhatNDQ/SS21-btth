package com.re.btth.dto.response;

import com.re.btth.entity.Prescription;
import com.re.btth.entity.PrescriptionMedicine;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Data
@Builder
@AllArgsConstructor
public class PrescriptionResponse {
    private Long id;
    private Long patientId;
    private String patientName;
    private Long doctorId;
    private String doctorName;
    private Long appointmentId;
    private String diagnosis;
    private String notes;
    private LocalDateTime createdAt;
    private List<MedicinePrescriptionItem> medicines;

    @Data
    @Builder
    @AllArgsConstructor
    public static class MedicinePrescriptionItem {
        private Long medicineId;
        private String medicineName;
        private Integer quantity;
        private String dosage;
        private String instructions;
    }

    public static PrescriptionResponse fromPrescription(Prescription prescription) {
        List<MedicinePrescriptionItem> items = prescription.getPrescriptionMedicines().stream()
                .map(pm -> MedicinePrescriptionItem.builder()
                        .medicineId(pm.getMedicine().getId())
                        .medicineName(pm.getMedicine().getName())
                        .quantity(pm.getQuantity())
                        .dosage(pm.getDosage())
                        .instructions(pm.getInstructions())
                        .build())
                .collect(Collectors.toList());

        return PrescriptionResponse.builder()
                .id(prescription.getId())
                .patientId(prescription.getPatient().getId())
                .patientName(prescription.getPatient().getUser().getFullName())
                .doctorId(prescription.getDoctor().getId())
                .doctorName(prescription.getDoctor().getUser().getFullName())
                .appointmentId(prescription.getAppointment().getId())
                .diagnosis(prescription.getDiagnosis())
                .notes(prescription.getNotes())
                .createdAt(prescription.getCreatedAt())
                .medicines(items)
                .build();
    }
}
