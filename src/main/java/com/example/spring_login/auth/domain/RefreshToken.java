package com.example.spring_login.auth.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import java.time.Instant;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "refresh_tokens", indexes = {
	@Index(name = "idx_refresh_sub", columnList = "subject")
})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RefreshToken {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@Column(nullable = false, length = 100)
	private String subject; // email

	@Column(nullable = false, length = 200)
	private String tokenHash;

	@Column(nullable = false)
	private Instant createdAt;

	@Column
	private Instant revokedAt;

	public RefreshToken(String subject, String tokenHash) {
		this.subject = subject;
		this.tokenHash = tokenHash;
		this.createdAt = Instant.now();
	}

	public boolean isActive() {
		return revokedAt == null;
	}

	public void revoke() {
		this.revokedAt = Instant.now();
	}
}


