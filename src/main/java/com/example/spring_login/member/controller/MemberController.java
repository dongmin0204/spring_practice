package com.example.spring_login.member.controller;

import com.example.spring_login.member.dto.MemberSignupRequest;
import com.example.spring_login.member.dto.MemberProfileResponse;
import com.example.spring_login.member.service.MemberService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.GetMapping;
import java.security.Principal;

@RestController
@RequestMapping("/members")
public class MemberController {

	private final MemberService memberService;

	public MemberController(MemberService memberService) {
		this.memberService = memberService;
	}

	@PostMapping("/signup")
	public ResponseEntity<Long> signup(@Valid @RequestBody MemberSignupRequest request) {
		Long id = memberService.signup(request);
		return ResponseEntity.ok(id);
	}

	@GetMapping("/me")
	public ResponseEntity<MemberProfileResponse> me(Principal principal) {
		return ResponseEntity.ok(memberService.getProfile(principal.getName()));
	}
}
