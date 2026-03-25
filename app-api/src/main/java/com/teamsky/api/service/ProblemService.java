package com.teamsky.api.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.teamsky.api.dto.request.ProblemSubmitRequest;
import com.teamsky.api.dto.response.ProblemHistoryDetailResponse;
import com.teamsky.api.dto.response.ProblemResponse;
import com.teamsky.api.dto.response.ProblemSubmitResponse;
import com.teamsky.domain.exception.NoMoreProblemException;
import com.teamsky.domain.history.entity.AnswerHistory;
import com.teamsky.domain.history.enums.ProgressStatus;
import com.teamsky.domain.history.entity.UserProblemProgress;
import com.teamsky.domain.problem.entity.Choice;
import com.teamsky.domain.problem.entity.Problem;
import com.teamsky.domain.problem.enums.ProblemType;
import com.teamsky.domain.problem.enums.ScoringStatus;
import com.teamsky.domain.user.entity.User;
import com.teamsky.infrastructure.repository.AnswerHistoryRepository;
import com.teamsky.infrastructure.repository.ProblemRepository;
import com.teamsky.infrastructure.repository.UserProblemProgressRepository;
import com.teamsky.infrastructure.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProblemService {

    private final ProblemRepository problemRepository;
    private final UserProblemProgressRepository progressRepository;
    private final AnswerHistoryRepository answerHistoryRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    @Transactional
    public ProblemResponse getRandomUnsolvedProblem(Long userId, Long chapterId, Long lastSkippedProblemId) {
        // 직전 문제 ID 있을 경우 문제 skip 처리
        if (lastSkippedProblemId != null) {
            skipProblem(lastSkippedProblemId, userId);
        }
        Problem problem = problemRepository.findRandomUnsolvedProblem(userId, chapterId, lastSkippedProblemId)
                .orElseThrow(() -> new NoMoreProblemException("더 이상 풀 수 있는 새로운 문제가 없습니다."));
        return ProblemResponse.from(problem);
    }

    @Transactional
    public ProblemSubmitResponse submitAnswer(Long problemId, ProblemSubmitRequest request) {
        Problem problem = problemRepository.findById(problemId)
                .orElseThrow(() -> new IllegalArgumentException("문제를 찾을 수 없습니다."));

        User user = userRepository.findById(request.userId())
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));

        // 1. 순수 도메인 비즈니스 로직(score) 호출을 통한 채점
        ScoringStatus status = problem.score(request.submittedAnswers());

        // 2. 단건 진행률 및 이력 저장 전략
        progressRepository.save(new UserProblemProgress(user, problemId, ProgressStatus.SOLVED));

        String submittedAnswerJson;
        try {
            submittedAnswerJson = objectMapper.writeValueAsString(request.submittedAnswers());
        } catch (JsonProcessingException e) {
            submittedAnswerJson = String.join(",", request.submittedAnswers());
        }

        // Append-Only 한 풀이 이력 적재
        answerHistoryRepository.save(new AnswerHistory(user, problem, submittedAnswerJson, status));

        // 3. 통계 반영 (정답일 경우 1, 그외 모두 0으로 방어적 처리) -> Atomic DB 쿼리 발송
        int isCorrect = (status == ScoringStatus.CORRECT) ? 1 : 0;
        problemRepository.incrementSolveCountsAtomic(problemId, isCorrect);

        // 4. 추출된 실제 정답
        String correctAnswerStr = extractCorrectAnswer(problem);

        return new ProblemSubmitResponse(status, problem.getExplanation(), correctAnswerStr);
    }

    @Transactional
    public void skipProblem(Long problemId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("사용자를 찾을 수 없습니다."));
        progressRepository.save(new UserProblemProgress(user, problemId, ProgressStatus.SKIPPED));
    }

    @Transactional(readOnly = true)
    public ProblemHistoryDetailResponse getProblemHistory(Long userId, Long problemId) {
        AnswerHistory history = answerHistoryRepository.findTopByUser_IdAndProblem_IdOrderByCreatedAtDesc(userId, problemId)
                .orElseThrow(() -> new IllegalArgumentException("해당 풀이 이력을 찾을 수 없습니다."));

        return ProblemHistoryDetailResponse.from(history, extractCorrectAnswer(history.getProblem()));
    }

    private String extractCorrectAnswer(Problem problem) {
        if (problem.getType() == ProblemType.SUBJECTIVE) {
            return problem.getSubjectiveAnswer();
        } else {
            List<String> correctIds = problem.getChoices().stream()
                    .filter(Choice::isCorrect)
                    .map(c -> String.valueOf(c.getId()))
                    .toList();
            try {
                return objectMapper.writeValueAsString(correctIds);
            } catch (JsonProcessingException e) {
                return String.join(",", correctIds);
            }
        }
    }
}
