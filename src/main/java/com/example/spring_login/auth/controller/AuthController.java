package com.example.spring_login.auth.controller;

import com.example.spring_login.auth.dto.AuthDtos;
import com.example.spring_login.auth.service.AuthService;
import com.example.spring_login.member.dto.MemberSignupRequest;
import jakarta.validation.Valid;
import java.security.Principal;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
public class AuthController {

	private final AuthService authService;

	public AuthController(AuthService authService) {
		this.authService = authService;
	}

	@PostMapping("/signup")
	public ResponseEntity<Long> signup(@Valid @RequestBody MemberSignupRequest request) {
		return ResponseEntity.ok(authService.signup(request.email(), request.password(), request.name()));
	}

	@PostMapping("/login")
	public ResponseEntity<AuthDtos.TokenResponse> login(@Valid @RequestBody AuthDtos.LoginRequest request) {
		return ResponseEntity.ok(authService.login(request));
	}

	@PostMapping("/refresh")
	public ResponseEntity<AuthDtos.TokenResponse> refresh(@Valid @RequestBody AuthDtos.RefreshRequest request) {
		return ResponseEntity.ok(authService.refresh(request));
	}

	@PostMapping("/logout")
	public ResponseEntity<Void> logout(Principal principal, @RequestBody AuthDtos.RefreshRequest request) {
		authService.logout(principal.getName(), request.refreshToken());
		return ResponseEntity.noContent().build();
	}
}


