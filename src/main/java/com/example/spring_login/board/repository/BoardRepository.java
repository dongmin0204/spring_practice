package com.example.spring_login.board.repository;

import com.example.spring_login.board.domain.Board;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BoardRepository extends JpaRepository<Board, Long> {
}


