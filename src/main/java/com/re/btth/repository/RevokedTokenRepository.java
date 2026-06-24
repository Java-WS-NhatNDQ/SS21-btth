package com.re.btth.repository;

import com.re.btth.entity.RevokedToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface RevokedTokenRepository extends JpaRepository<RevokedToken, Long> {
    Optional<RevokedToken> findByJti(String jti);
    boolean existsByJti(String jti);
    void deleteByExpiresAtBefore(LocalDateTime now);
}
