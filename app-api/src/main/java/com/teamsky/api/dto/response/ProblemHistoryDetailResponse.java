package com.teamsky.api.dto.response;

import com.teamsky.domain.history.entity.AnswerHistory;
import com.teamsky.domain.problem.enums.ScoringStatus;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

@Schema(description = "풀었던 문제에 대한 상세 조회 응답 DTO")
public record ProblemHistoryDetailResponse(
    
    @Schema(description = "채점 결과", example = "INCORRECT")
    ScoringStatus scoringStatus,
    
    @Schema(description = "본인이 제출했던 답안 내역", example = "[\"3\"]")
    String submittedAnswer,
    
    @Schema(description = "실제 정답 데이터", example = "[\"1\", \"2\"]")
    String correctAnswer,
    
    @Schema(description = "상세 해설", example = "정답에 대한 설명입니다.")
    String explanation,
    
    @Schema(description = "전체 유저 정답률", example = "50")
    Integer correctRate,
    
    @Schema(description = "풀이 제출 일시")
    LocalDateTime solvedAt
) {
    public static ProblemHistoryDetailResponse from(AnswerHistory history, String correctAnswerStr) {
        return new ProblemHistoryDetailResponse(
            history.getScoringStatus(),
            history.getSubmittedAnswer(),
            correctAnswerStr,
            history.getProblem().getExplanation(),
            history.getProblem().getCorrectRate(),
            history.getCreatedAt()
        );
    }
}
