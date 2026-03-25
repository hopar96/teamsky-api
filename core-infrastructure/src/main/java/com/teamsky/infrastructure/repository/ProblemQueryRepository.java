package com.teamsky.infrastructure.repository;

import com.teamsky.domain.problem.entity.Problem;

import java.util.Optional;

public interface ProblemQueryRepository {
    Optional<Problem> findRandomUnsolvedProblem(Long userId, Long chapterId, Long lastSkippedProblemId);
}
