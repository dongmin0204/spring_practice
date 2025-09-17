package com.example.spring_login.board.controller;

import com.example.spring_login.board.dto.BoardDtos;
import com.example.spring_login.board.service.BoardService;
import jakarta.validation.Valid;
import java.security.Principal;
import java.util.List;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/boards")
public class BoardController {

	private final BoardService boardService;

	public BoardController(BoardService boardService) {
		this.boardService = boardService;
	}

	@PostMapping
	public ResponseEntity<Long> create(Principal principal, @Valid @RequestBody BoardDtos.CreateRequest request) {
		Long id = boardService.create(principal.getName(), request);
		return ResponseEntity.ok(id);
	}

	@GetMapping
	public ResponseEntity<List<BoardDtos.Response>> list() {
		return ResponseEntity.ok(boardService.list());
	}

	@GetMapping("/{id}")
	public ResponseEntity<BoardDtos.Response> get(@PathVariable Long id) {
		return ResponseEntity.ok(boardService.get(id));
	}

	@PutMapping("/{id}")
	public ResponseEntity<Void> update(@PathVariable Long id, Principal principal, @Valid @RequestBody BoardDtos.UpdateRequest request) {
		boardService.update(id, principal.getName(), request);
		return ResponseEntity.noContent().build();
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id, Principal principal) {
		boardService.delete(id, principal.getName());
		return ResponseEntity.noContent().build();
	}
}


