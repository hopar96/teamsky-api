package com.teamsky.api.dto.response;

import com.teamsky.domain.problem.enums.ScoringStatus;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "문제 채점 결과 응답 DTO")
public record ProblemSubmitResponse(
    
    @Schema(description = "채점 결과", example = "PARTIAL")
    ScoringStatus scoringStatus,
    
    @Schema(description = "해설", example = "스택에는 기본타입과 객체참조변수가 저장됩니다.")
    String explanation,
    
    @Schema(description = "실제 정답 (객관식은 정답 ID 목록, 주관식은 텍스트 정답 배열화)", example = "[\"1\", \"2\"]")
    String correctAnswer
) {
}
