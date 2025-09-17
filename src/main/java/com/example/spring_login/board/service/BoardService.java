package com.example.spring_login.board.service;

import com.example.spring_login.board.domain.Board;
import com.example.spring_login.board.dto.BoardDtos;
import com.example.spring_login.board.repository.BoardRepository;
import com.example.spring_login.member.domain.Member;
import com.example.spring_login.member.service.MemberService;
import java.util.List;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BoardService {

	private final BoardRepository boardRepository;
	private final MemberService memberService;

	public BoardService(BoardRepository boardRepository, MemberService memberService) {
		this.boardRepository = boardRepository;
		this.memberService = memberService;
	}

	@Transactional
	public Long create(String email, BoardDtos.CreateRequest request) {
		Member author = memberService.getByEmail(email);
		Board board = new Board(request.title(), request.content(), author);
		return boardRepository.save(board).getId();
	}

	@Transactional(readOnly = true)
	public List<BoardDtos.Response> list() {
		return boardRepository.findAll().stream()
			.map(b -> new BoardDtos.Response(b.getId(), b.getTitle(), b.getContent(), b.getAuthor().getId(), b.getAuthor().getEmail()))
			.collect(Collectors.toList());
	}

	@Transactional(readOnly = true)
	public BoardDtos.Response get(Long id) {
		Board b = boardRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("board not found"));
		return new BoardDtos.Response(b.getId(), b.getTitle(), b.getContent(), b.getAuthor().getId(), b.getAuthor().getEmail());
	}

	@Transactional
	public void update(Long id, String email, BoardDtos.UpdateRequest request) {
		Board b = boardRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("board not found"));
		if (!b.getAuthor().getEmail().equals(email)) {
			throw new IllegalStateException("forbidden");
		}
		b.update(request.title(), request.content());
	}

	@Transactional
	public void delete(Long id, String email) {
		Board b = boardRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("board not found"));
		if (!b.getAuthor().getEmail().equals(email)) {
			throw new IllegalStateException("forbidden");
		}
		boardRepository.delete(b);
	}
}


