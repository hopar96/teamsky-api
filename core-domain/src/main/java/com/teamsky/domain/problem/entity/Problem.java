package com.teamsky.domain.problem.entity;

import com.teamsky.domain.chapter.entity.Chapter;
import jakarta.persistence.*;
import com.teamsky.domain.problem.enums.ProblemType;
import com.teamsky.domain.problem.enums.ScoringStatus;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "problems")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Problem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "chapter_id", nullable = false)
    private Chapter chapter;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ProblemType type;

    // 주관식 정답 (객관식일 경우 null)
    @Column(columnDefinition = "TEXT")
    private String subjectiveAnswer;

    // 총 답변 수
    @Column(nullable = false)
    private long totalSolveCount = 0;

    // 총 정답 수
    @Column(nullable = false)
    private long correctSolveCount = 0;

    // 해설
    @Column(columnDefinition = "TEXT")
    private String explanation;

    @OneToMany(mappedBy = "problem", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Choice> choices = new ArrayList<>();

    public Problem(Chapter chapter, String content, ProblemType type, String subjectiveAnswer, String explanation) {
        this.chapter = chapter;
        this.content = content;
        this.type = type;
        this.subjectiveAnswer = subjectiveAnswer;
        this.explanation = explanation;
    }

    public void addChoice(Choice choice) {
        this.choices.add(choice);
    }

    /**
     * 핵심 비즈니스 로직: 제출된 답안에 대한 부분 정답(Scoring) 채점
     * @param submittedAnswers 사용자가 제출한 정답 ID 리스트 (주관식일 경우 단일 스트링 리스트)
     * @return ScoringStatus (정답, 부분 정답, 오답)
     */
    public ScoringStatus score(List<String> submittedAnswers) {
        if (submittedAnswers == null || submittedAnswers.isEmpty()) {
            return ScoringStatus.INCORRECT;
        }

        // 1. 주관식 채점 로직
        if (this.type == ProblemType.SUBJECTIVE) {
            String submitted = submittedAnswers.get(0).trim();
            // 주관식은 완벽히 맞을 경우만 정답, 그 외 오답
            return submitted.equalsIgnoreCase(this.subjectiveAnswer.trim()) 
                    ? ScoringStatus.CORRECT 
                    : ScoringStatus.INCORRECT;
        }

        // 2. 객관식 채점 로직 (복수 정답 가능)
        List<String> correctChoiceIds = this.choices.stream()
                .filter(Choice::isCorrect)
                .map(choice -> String.valueOf(choice.getId()))
                .toList();

        Set<String> correctSet = new HashSet<>(correctChoiceIds);
        Set<String> submittedSet = new HashSet<>(submittedAnswers);

        // 교집합 연산 (제출한 답 중, 실제 정답에 속하는 항목 수 추출)
        Set<String> intersection = new HashSet<>(submittedSet);
        intersection.retainAll(correctSet);

        if (intersection.isEmpty()) {
            // 정답 요소가 하나도 안 겹치면 오답
            return ScoringStatus.INCORRECT;     
        } else if (intersection.size() == correctSet.size() && submittedSet.size() == correctSet.size()) {
            // 치우침 없이 정답과 완벽히 동일하면 전체 정답
            return ScoringStatus.CORRECT;       
        } else {
            // 그 외: 정답을 1개라도 맞췄으나 오답을 포함한 경우, 정답 중 일부만 맞춘 경우 모두 부분 정답
            return ScoringStatus.PARTIAL;       
        }
    }

    /**
     * 핵심 비즈니스 로직: 정답률 계산 (30명 이상 응시 시점에만 노출)
     * @return 소수점 첫째 자리까지의 정답률 (조건 미달 시 null)
     */
    public Integer getCorrectRate() {
        if (this.totalSolveCount >= 30) {
            return (int) Math.round(((double) this.correctSolveCount / this.totalSolveCount) * 100);
        }
        return null; // 30명 미만 푼 경우 정답률 비노출
    }
}
