package com.teamsky.infrastructure.repository;

import com.teamsky.domain.problem.entity.Problem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ProblemRepository extends JpaRepository<Problem, Long>, ProblemQueryRepository {

    // 정답 제출 시 통계 카운트를 DB 수준에서 Atomic(원자적)하게 Update하여 Lost Update(동시성 문제)를 방지하는 쿼리입니다.
    // 완전 정답(CORRECT)일 경우 isCorrect는 1, 아니면 0을 주입받습니다.
    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE Problem p SET p.totalSolveCount = p.totalSolveCount + 1, " +
           "p.correctSolveCount = p.correctSolveCount + :isCorrect " +
           "WHERE p.id = :problemId")
    void incrementSolveCountsAtomic(@Param("problemId") Long problemId, @Param("isCorrect") int isCorrect);
}
