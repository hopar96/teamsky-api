package com.teamsky.infrastructure.repository;

import com.teamsky.domain.history.entity.AnswerHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AnswerHistoryRepository extends JpaRepository<AnswerHistory, Long> {
    
    // 특정 유저가 특정 문제에 대해 제출한 최신 이력 단건 조회 (여러번 풀었을 가능성 대응)
    Optional<AnswerHistory> findTopByUser_IdAndProblem_IdOrderByCreatedAtDesc(Long userId, Long problemId);
}
