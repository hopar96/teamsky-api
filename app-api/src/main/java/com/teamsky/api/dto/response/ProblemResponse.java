package com.teamsky.api.dto.response;

import com.teamsky.domain.problem.entity.Problem;
import com.teamsky.domain.problem.enums.ProblemType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "문제 제공 응답 DTO")
public record ProblemResponse(
    @Schema(description = "문제 ID", example = "1")
    Long id,
    
    @Schema(description = "문제 내용", example = "다음 중 자바의 스택 메모리에 불변으로 저장되는 것은?")
    String content,
    
    @Schema(description = "문제 유형", example = "MULTIPLE_CHOICE")
    ProblemType type,
    
    @Schema(description = "선택지 목록 (객관식일 경우만 존재)")
    List<ChoiceResponse> choices,
    
    @Schema(description = "정답률 (30명 이상 푼 경우에만 노출되며, 미만일 경우 null)", example = "45")
    Integer correctRate
) {
    public static ProblemResponse from(Problem problem) {
        return new ProblemResponse(
            problem.getId(),
            problem.getContent(),
            problem.getType(),
            problem.getChoices().stream().map(ChoiceResponse::from).toList(),
            problem.getCorrectRate()
        );
    }
}
