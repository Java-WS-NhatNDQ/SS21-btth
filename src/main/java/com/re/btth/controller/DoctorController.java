package com.re.btth.controller;

import com.re.btth.dto.request.PrescriptionRequest;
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

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/doctors")
@RequiredArgsConstructor
@PreAuthorize("hasRole('DOCTOR')")
public class DoctorController {

    private final AppointmentService appointmentService;
    private final PrescriptionService prescriptionService;

    @GetMapping("/appointments/today")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getTodayAppointments(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<AppointmentResponse> appointments = appointmentService
                .getAppointmentsByDoctorAndDate(userDetails.getUserId(), LocalDate.now());
        return ResponseEntity.ok(ApiResponse.success("Success", appointments));
    }

    @GetMapping("/appointments")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAllAppointments(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<AppointmentResponse> appointments = appointmentService
                .getAppointmentsByDoctor(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Success", appointments));
    }

    @GetMapping("/appointments/date")
    public ResponseEntity<ApiResponse<List<AppointmentResponse>>> getAppointmentsByDate(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @RequestParam LocalDate date) {
        List<AppointmentResponse> appointments = appointmentService
                .getAppointmentsByDoctorAndDate(userDetails.getUserId(), date);
        return ResponseEntity.ok(ApiResponse.success("Success", appointments));
    }

    @PostMapping("/prescriptions")
    public ResponseEntity<ApiResponse<PrescriptionResponse>> createPrescription(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody PrescriptionRequest request) {
        PrescriptionResponse response = prescriptionService
                .createPrescription(userDetails.getUserId(), request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Prescription created", response));
    }

    @GetMapping("/prescriptions")
    public ResponseEntity<ApiResponse<List<PrescriptionResponse>>> getMyPrescriptions(
            @AuthenticationPrincipal CustomUserDetails userDetails) {
        List<PrescriptionResponse> prescriptions = prescriptionService
                .getPrescriptionsByDoctor(userDetails.getUserId());
        return ResponseEntity.ok(ApiResponse.success("Success", prescriptions));
    }
}
