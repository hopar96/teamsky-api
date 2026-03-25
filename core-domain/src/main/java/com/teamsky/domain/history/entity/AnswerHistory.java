package com.teamsky.domain.history.entity;

import com.teamsky.domain.problem.entity.Problem;
import com.teamsky.domain.problem.enums.ScoringStatus;
import com.teamsky.domain.user.entity.User;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.springframework.data.annotation.CreatedDate;
import org.springframework.data.jpa.domain.support.AuditingEntityListener;

import java.time.LocalDateTime;

@Entity
@Table(name = "answer_histories")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@EntityListeners(AuditingEntityListener.class)
public class AnswerHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private Problem problem;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String submittedAnswer; 

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ScoringStatus scoringStatus;

    @CreatedDate
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public AnswerHistory(User user, Problem problem, String submittedAnswer, ScoringStatus scoringStatus) {
        this.user = user;
        this.problem = problem;
        this.submittedAnswer = submittedAnswer;
        this.scoringStatus = scoringStatus;
        this.createdAt = LocalDateTime.now();
    }
}
