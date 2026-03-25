package com.teamsky.domain.history.entity;

import com.teamsky.domain.history.enums.ProgressStatus;
import com.teamsky.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_problem_progress",
       indexes = {@Index(name = "idx_user_problem", columnList = "user_id, problem_id")})
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class UserProblemProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "problem_id", nullable = false)
    private Long problemId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProgressStatus status;

    @Column(nullable = false)
    private LocalDateTime updatedAt;

    public UserProblemProgress(User user, Long problemId, ProgressStatus status) {
        this.user = user;
        this.problemId = problemId;
        this.status = status;
        this.updatedAt = LocalDateTime.now();
    }
}
