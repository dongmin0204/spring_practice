package com.example.spring_login.board.dto;

import jakarta.validation.constraints.NotBlank;

public class BoardDtos {

	public record CreateRequest(
		@NotBlank String title,
		@NotBlank String content
	) {}

	public record UpdateRequest(
		@NotBlank String title,
		@NotBlank String content
	) {}

	public record Response(
		Long id,
		String title,
		String content,
		Long authorId,
		String authorEmail
	) {}
}


