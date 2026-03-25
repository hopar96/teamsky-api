package com.teamsky.api.dto.response;

import com.teamsky.domain.problem.entity.Choice;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "선택지 응답 정보")
public record ChoiceResponse(
    @Schema(description = "선택지 ID", example = "10")
    Long id,
    
    @Schema(description = "선택지 내용", example = "객체 참조 변수")
    String content
) {
    public static ChoiceResponse from(Choice choice) {
        return new ChoiceResponse(choice.getId(), choice.getContent());
    }
}
