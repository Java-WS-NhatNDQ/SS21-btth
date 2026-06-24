package com.re.btth.dto.response;

import com.re.btth.entity.Doctor;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class DoctorResponse {
    private Long id;
    private String username;
    private String fullName;
    private String email;
    private String phone;
    private String specialization;
    private String qualification;

    public static DoctorResponse fromDoctor(Doctor doctor) {
        return DoctorResponse.builder()
                .id(doctor.getId())
                .username(doctor.getUser().getUsername())
                .fullName(doctor.getUser().getFullName())
                .email(doctor.getUser().getEmail())
                .phone(doctor.getUser().getPhone())
                .specialization(doctor.getSpecialization())
                .qualification(doctor.getQualification())
                .build();
    }
}
