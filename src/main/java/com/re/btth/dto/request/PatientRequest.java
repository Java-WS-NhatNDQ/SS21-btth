package com.re.btth.dto.request;

import lombok.Data;

import java.time.LocalDate;

@Data
public class PatientRequest {
    private LocalDate dateOfBirth;
    private String gender;
    private String address;
    private String medicalHistory;
}
