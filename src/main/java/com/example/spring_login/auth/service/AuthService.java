package com.example.spring_login.auth.service;

import com.example.spring_login.auth.domain.RefreshToken;
import com.example.spring_login.auth.dto.AuthDtos;
import com.example.spring_login.auth.jwt.JwtProvider;
import com.example.spring_login.auth.repository.RefreshTokenRepository;
import com.example.spring_login.member.domain.Member;
import com.example.spring_login.member.service.MemberService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

	private final AuthenticationManager authenticationManager;
	private final JwtProvider jwtProvider;
	private final RefreshTokenRepository refreshTokenRepository;
	private final MemberService memberService;
	private final PasswordEncoder passwordEncoder;

	public AuthService(AuthenticationManager authenticationManager, JwtProvider jwtProvider, RefreshTokenRepository refreshTokenRepository, MemberService memberService, PasswordEncoder passwordEncoder) {
		this.authenticationManager = authenticationManager;
		this.jwtProvider = jwtProvider;
		this.refreshTokenRepository = refreshTokenRepository;
		this.memberService = memberService;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public Long signup(String email, String password, String name) {
		return memberService.signup(new com.example.spring_login.member.dto.MemberSignupRequest(email, password, name));
	}

	@Transactional
	public AuthDtos.TokenResponse login(AuthDtos.LoginRequest request) {
		Authentication auth = authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(request.email(), request.password()));
		String access = jwtProvider.generateAccessToken(auth.getName());
		String refresh = jwtProvider.generateRefreshToken(auth.getName());
		refreshTokenRepository.save(new RefreshToken(auth.getName(), sha256(refresh)));
		return new AuthDtos.TokenResponse(access, refresh);
	}

	@Transactional
	public AuthDtos.TokenResponse refresh(AuthDtos.RefreshRequest req) {
		String subject = jwtProvider.parse(req.refreshToken()).getSubject();
		refreshTokenRepository.findTopBySubjectAndTokenHashAndRevokedAtIsNullOrderByIdDesc(subject, sha256(req.refreshToken()))
			.orElseThrow(() -> new IllegalArgumentException("invalid refresh"));
		String newAccess = jwtProvider.generateAccessToken(subject);
		return new AuthDtos.TokenResponse(newAccess, req.refreshToken());
	}

	@Transactional
	public void logout(String subject, String refreshToken) {
		refreshTokenRepository.findTopBySubjectAndTokenHashAndRevokedAtIsNullOrderByIdDesc(subject, sha256(refreshToken))
			.ifPresent(RefreshToken::revoke);
	}

	private String sha256(String value) {
		try {
			MessageDigest md = MessageDigest.getInstance("SHA-256");
			byte[] hash = md.digest(value.getBytes(StandardCharsets.UTF_8));
			StringBuilder sb = new StringBuilder();
			for (byte b : hash) sb.append(String.format("%02x", b));
			return sb.toString();
		} catch (NoSuchAlgorithmException e) {
			throw new RuntimeException(e);
		}
	}
}


