package com.re.btth.service;

import com.re.btth.dto.request.CreateDoctorRequest;
import com.re.btth.dto.request.DoctorRequest;
import com.re.btth.dto.response.DoctorResponse;
import com.re.btth.entity.Doctor;
import com.re.btth.entity.User;
import com.re.btth.enums.Role;
import com.re.btth.exception.BadRequestException;
import com.re.btth.exception.ResourceNotFoundException;
import com.re.btth.repository.DoctorRepository;
import com.re.btth.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DoctorService {

    private static final Logger log = LoggerFactory.getLogger(DoctorService.class);

    private final DoctorRepository doctorRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public DoctorResponse createDoctor(CreateDoctorRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(Role.DOCTOR)
                .enabled(true)
                .build();
        user = userRepository.save(user);

        Doctor doctor = Doctor.builder()
                .user(user)
                .specialization(request.getSpecialization())
                .qualification(request.getQualification())
                .build();
        doctor = doctorRepository.save(doctor);

        log.info("Doctor created successfully: {}", user.getUsername());
        return DoctorResponse.fromDoctor(doctor);
    }

    public List<DoctorResponse> getAllDoctors() {
        return doctorRepository.findAll().stream()
                .map(DoctorResponse::fromDoctor)
                .collect(Collectors.toList());
    }

    public DoctorResponse getDoctorById(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
        return DoctorResponse.fromDoctor(doctor);
    }

    @Transactional
    public DoctorResponse updateDoctor(Long id, DoctorRequest request) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
        doctor.setSpecialization(request.getSpecialization());
        if (request.getQualification() != null) {
            doctor.setQualification(request.getQualification());
        }
        doctor = doctorRepository.save(doctor);
        return DoctorResponse.fromDoctor(doctor);
    }

    @Transactional
    public void deleteDoctor(Long id) {
        Doctor doctor = doctorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Doctor", id));
        User user = doctor.getUser();
        doctorRepository.delete(doctor);
        userRepository.delete(user);
        log.info("Doctor deleted successfully: {}", user.getUsername());
    }
}
