package com.teamsky.infrastructure.repository;

import com.teamsky.domain.history.entity.UserProblemProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface UserProblemProgressRepository extends JpaRepository<UserProblemProgress, Long> {
    
    // 특정 유저의 특정 문제 제출 또는 건너뛰기 여부를 파악하기 위한 조기 조회 메서드
    @Query("SELECT upp FROM UserProblemProgress upp WHERE upp.user.id = :userId AND upp.problemId = :problemId")
    Optional<UserProblemProgress> findByUserIdAndProblemId(@Param("userId") Long userId, @Param("problemId") Long problemId);
}
