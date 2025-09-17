package com.example.spring_login.auth.repository;

import com.example.spring_login.auth.domain.RefreshToken;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
	Optional<RefreshToken> findTopBySubjectAndTokenHashAndRevokedAtIsNullOrderByIdDesc(String subject, String tokenHash);
}


