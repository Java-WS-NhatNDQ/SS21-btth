package com.re.btth.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class DoctorRequest {
    @NotBlank(message = "Specialization is required")
    private String specialization;

    private String qualification;
}
