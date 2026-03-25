package com.teamsky.api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.List;

@Schema(description = "문제 제출 요청 DTO")
public record ProblemSubmitRequest(
    
    @Schema(description = "제출할 답안 리스트 (객관식은 선택지 PK 파라미터 리스트, 주관식은 단일 문자열 리스트)", example = "[\"1\", \"3\"]")
    @NotEmpty(message = "답안을 하나 이상 제출해야 합니다.")
    List<String> submittedAnswers,

    @Schema(description = "사용자 ID (실무에서는 Header Token 기반 인증 처리를 권장합니다)", example = "100")
    @NotNull(message = "사용자 ID는 필수입니다.")
    Long userId
) {
}
