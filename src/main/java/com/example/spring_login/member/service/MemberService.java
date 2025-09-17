package com.example.spring_login.member.service;

import com.example.spring_login.member.domain.Member;
import com.example.spring_login.member.dto.MemberSignupRequest;
import com.example.spring_login.member.repository.MemberRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MemberService {

	private final MemberRepository memberRepository;
	private final PasswordEncoder passwordEncoder;

	public MemberService(MemberRepository memberRepository, PasswordEncoder passwordEncoder) {
		this.memberRepository = memberRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Transactional
	public Long signup(MemberSignupRequest request) {
		String encodedPassword = passwordEncoder.encode(request.password());
		Member member = new Member(request.email(), encodedPassword, request.name());
		return memberRepository.save(member).getId();
	}

	@Transactional(readOnly = true)
	public Member getByEmail(String email) {
		return memberRepository.findByEmail(email)
			.orElseThrow(() -> new IllegalArgumentException("member not found"));
	}

	@Transactional(readOnly = true)
	public com.example.spring_login.member.dto.MemberProfileResponse getProfile(String email) {
		Member m = getByEmail(email);
		return new com.example.spring_login.member.dto.MemberProfileResponse(m.getId(), m.getEmail(), m.getName());
	}
}
