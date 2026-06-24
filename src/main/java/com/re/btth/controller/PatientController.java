package com.re.btth.controller;

import com.re.btth.dto.request.AppointmentRequest;
import com.re.btth.dto.response.ApiResponse;
import com.re.btth.dto.response.AppointmentResponse;
import com.re.btth.dto.response.PrescriptionResponse;
import com.re.btth.security.CustomUserDetails;
import com.re.btth.service.AppointmentService;
import com.re.btth.service.PrescriptionService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
@RequiredArgsConstructor
@PreAuthorize("hasRole('PATIENT')")
public class PatientController {

    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    @PostMapping("/appointments")
    public ResponseEntity<ApiResponse<AppointmentResponse>> bookAppointment(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody AppointmentRequest request) {
        AppointmentResponse response = appointmentService
                .createAppointment(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Appointment booked successfully", response));
    }

    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getMyAppointments(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<AppointmentResponse> appointments = appointmentService
                .getAppointmentsByPatient(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Success", appointments));
    }

    @GetMapping("/prescriptions")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getMyPrescriptions(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<PrescriptionResponse> prescriptions = prescriptionService
                .getPrescriptionsByPatient(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Success", prescriptions));
    }
}
