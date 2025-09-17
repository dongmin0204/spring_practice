package com.example.spring_login.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public class AuthDtos {

	public record LoginRequest(
		@Email @NotBlank String email,
		@NotBlank String password
	) {}

	public record TokenResponse(
		String accessToken,
		String refreshToken
	) {}

	public record RefreshRequest(
		@NotBlank String refreshToken
	) {}
}


