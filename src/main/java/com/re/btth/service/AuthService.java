package com.re.btth.service;

import com.re.btth.dto.request.LoginRequest;
import com.re.btth.dto.request.RefreshTokenRequest;
import com.re.btth.dto.request.RegisterRequest;
import com.re.btth.dto.response.JwtResponse;
import com.re.btth.dto.response.UserResponse;
import com.re.btth.entity.User;
import com.re.btth.enums.Role;
import com.re.btth.exception.BadRequestException;
import com.re.btth.exception.TokenRefreshException;
import com.re.btth.exception.UnauthorizedException;
import com.re.btth.repository.UserRepository;
import com.re.btth.security.CustomUserDetails;
import com.re.btth.security.JwtTokenProvider;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public JwtResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        CustomUserDetails userDetails = (CustomUserDetails) authentication.getPrincipal();

        if (!userDetails.isEnabled()) {
            throw new UnauthorizedException("Account has been disabled");
        }

        String accessToken = jwtTokenProvider.generateAccessToken(
                userDetails.getUserId(), userDetails.getUsername(),
                userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));
        String refreshToken = jwtTokenProvider.generateRefreshToken(
                userDetails.getUserId(), userDetails.getUsername(),
                userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""));

        log.info("User logged in successfully: {}", request.getUsername());

        return JwtResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .userId(userDetails.getUserId())
                .username(userDetails.getUsername())
                .role(userDetails.getAuthorities().iterator().next().getAuthority().replace("ROLE_", ""))
                .build();
    }

    @Transactional
    public UserResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BadRequestException("Username already exists");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .email(request.getEmail())
                .phone(request.getPhone())
                .role(Role.PATIENT)
                .enabled(true)
                .build();

        user = userRepository.save(user);
        log.info("User registered successfully: {}", request.getUsername());
        return UserResponse.fromUser(user);
    }

    public JwtResponse refreshToken(RefreshTokenRequest request) {
        String refreshToken = request.getRefreshToken();

        try {
            Claims claims = jwtTokenProvider.parseToken(refreshToken);
            String tokenType = claims.get("token_type", String.class);

            if (!"REFRESH".equals(tokenType)) {
                throw new TokenRefreshException("Invalid token type");
            }

            if (!jwtTokenProvider.validateToken(refreshToken)) {
                throw new TokenRefreshException("Refresh token has been revoked");
            }

            Long userId = Long.parseLong(claims.getSubject());
            String username = claims.get("username", String.class);
            String role = claims.get("role", String.class);

            jwtTokenProvider.revokeToken(refreshToken);

            String newAccessToken = jwtTokenProvider.generateAccessToken(userId, username, role);
            String newRefreshToken = jwtTokenProvider.generateRefreshToken(userId, username, role);

            log.info("Token refreshed successfully for user: {}", username);

            return JwtResponse.builder()
                    .accessToken(newAccessToken)
                    .refreshToken(newRefreshToken)
                    .tokenType("Bearer")
                    .userId(userId)
                    .username(username)
                    .role(role)
                    .build();

        } catch (ExpiredJwtException e) {
            throw new TokenRefreshException("Refresh token has expired. Please login again.");
        } catch (TokenRefreshException e) {
            throw e;
        } catch (Exception e) {
            throw new TokenRefreshException("Invalid refresh token");
        }
    }

    public void logout(String accessToken, String refreshToken) {
        if (accessToken != null) {
            jwtTokenProvider.revokeToken(accessToken.replace("Bearer ", ""));
        }
        if (refreshToken != null) {
            jwtTokenProvider.revokeToken(refreshToken);
        }
        log.info("User logged out successfully");
    }
}
