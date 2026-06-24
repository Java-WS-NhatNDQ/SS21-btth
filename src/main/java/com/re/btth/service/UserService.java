package com.re.btth.service;

import com.re.btth.dto.response.UserResponse;
import com.re.btth.entity.User;
import com.re.btth.enums.Role;
import com.re.btth.exception.ResourceNotFoundException;
import com.re.btth.repository.RevokedTokenRepository;
import com.re.btth.repository.UserRepository;
import com.re.btth.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class UserService {

    private static final Logger log = LoggerFactory.getLogger(UserService.class);

    private final UserRepository userRepository;
    private final RevokedTokenRepository revokedTokenRepository;
    private final JwtTokenProvider jwtTokenProvider;

    public List<UserResponse> getAllUsers() {
        return userRepository.findAll().stream()
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }

    public UserResponse getUserById(Long id) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
        return UserResponse.fromUser(user);
    }

    public List<UserResponse> getUsersByRole(Role role) {
        return userRepository.findAll().stream()
                .filter(u -> u.getRole() == role)
                .map(UserResponse::fromUser)
                .collect(Collectors.toList());
    }

    @Transactional
    public void toggleUserEnabled(Long userId, boolean enabled) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", userId));
        user.setEnabled(enabled);
        userRepository.save(user);
        log.info("User {} {} status changed to enabled={}", user.getUsername(), userId, enabled);
    }

    @Transactional
    public void forceLogout(Long userId) {
        log.info("Admin forced logout for user ID: {}", userId);
    }
}
