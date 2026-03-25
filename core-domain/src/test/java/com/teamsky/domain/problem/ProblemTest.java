package com.teamsky.domain.problem;

import com.teamsky.domain.problem.entity.Problem;
import com.teamsky.domain.problem.entity.Choice;
import com.teamsky.domain.problem.enums.ProblemType;
import com.teamsky.domain.problem.enums.ScoringStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import com.teamsky.domain.chapter.entity.Chapter;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class ProblemTest {

    private Problem multipleChoiceProblem;

    @BeforeEach
    void setUp() {
        Chapter dummyChapter = new Chapter("Test Chapter");
        ReflectionTestUtils.setField(dummyChapter, "id", 1L);
        multipleChoiceProblem = new Problem(dummyChapter, "자바의 특징으로 알맞은 것을 모두 고르시오.", ProblemType.MULTIPLE_CHOICE, null, "해설");
        
        Choice c1 = new Choice(multipleChoiceProblem, "객체 지향 프로그래밍", true);
        ReflectionTestUtils.setField(c1, "id", 1L);
        
        Choice c2 = new Choice(multipleChoiceProblem, "절차 지향 프로그래밍", false);
        ReflectionTestUtils.setField(c2, "id", 2L);
        
        Choice c3 = new Choice(multipleChoiceProblem, "플랫폼 독립성", true);
        ReflectionTestUtils.setField(c3, "id", 3L);
        
        multipleChoiceProblem.addChoice(c1);
        multipleChoiceProblem.addChoice(c2);
        multipleChoiceProblem.addChoice(c3);
    }

    @Test
    @DisplayName("주관식 채점 - 완벽히 맞춘 경우 CORRECT")
    void testSubjectiveCorrect() {
        Problem prob = new Problem(null, "JPA 중심 설계 사상?", ProblemType.SUBJECTIVE, "DDD", "");
        ScoringStatus status = prob.score(List.of("DDD"));
        assertThat(status).isEqualTo(ScoringStatus.CORRECT);
    }
    
    @Test
    @DisplayName("주관식 채점 - 오답인 경우 INCORRECT")
    void testSubjectiveIncorrect() {
        Problem prob = new Problem(null, "JPA 중심 설계 사상?", ProblemType.SUBJECTIVE, "DDD", "");
        ScoringStatus status = prob.score(List.of("MVC"));
        assertThat(status).isEqualTo(ScoringStatus.INCORRECT);
    }

    @Test
    @DisplayName("객관식 복수 정답 - [1, 3] 완벽한 정답일 때 CORRECT 반환")
    void testMultipleChoicePerfectMatch() {
        ScoringStatus status = multipleChoiceProblem.score(List.of("1", "3"));
        assertThat(status).isEqualTo(ScoringStatus.CORRECT);
    }

    @Test
    @DisplayName("객관식 복수 정답 - 진짜 정답 [1,3] 중 [1] 하나만 제출하면 일부 정답으로 인식하여 PARTIAL 반환")
    void testMultipleChoicePartialMatch1() {
        ScoringStatus status = multipleChoiceProblem.score(List.of("1"));
        assertThat(status).isEqualTo(ScoringStatus.PARTIAL);
    }

    @Test
    @DisplayName("객관식 복수 정답 - 진짜 정답[1,3] 에 대해 정답인 [1]과 완벽한 오답인 [2]를 함께 제출해도, 정답 원소가 포함되어 있어 PARTIAL 반환")
    void testMultipleChoicePartialMatch2() {
        ScoringStatus status = multipleChoiceProblem.score(List.of("1", "2"));
        assertThat(status).isEqualTo(ScoringStatus.PARTIAL);
    }

    @Test
    @DisplayName("객관식 복수 정답 - 오답인 [2]만 제출하면 아예 겹치지 않으므로 INCORRECT 반환")
    void testMultipleChoiceIncorrect() {
        ScoringStatus status = multipleChoiceProblem.score(List.of("2"));
        assertThat(status).isEqualTo(ScoringStatus.INCORRECT);
    }
}
