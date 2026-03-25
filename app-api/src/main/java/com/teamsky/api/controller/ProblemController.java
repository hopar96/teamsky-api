package com.teamsky.api.controller;

import com.teamsky.api.dto.request.ProblemSubmitRequest;
import com.teamsky.api.dto.response.ProblemHistoryDetailResponse;
import com.teamsky.api.dto.response.ProblemResponse;
import com.teamsky.api.dto.response.ProblemSubmitResponse;
import com.teamsky.api.service.ProblemService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Problem API", description = "단원별 문제 풀이 및 풀이 이력 조회 API")
@RestController
@RequestMapping("/api/v1/problems")
@RequiredArgsConstructor
public class ProblemController {

    private final ProblemService problemService;

    @Operation(summary = "안 푼 문제 랜덤 조회", description = "단원(chapter) 내에서 사용자가 풀지 않은 문제 중 1개를 랜덤으로 제공합니다. 건너뛰기한 문제는 Param으로 주입하여 배제합니다.")
    @GetMapping("/random")
    public ResponseEntity<ProblemResponse> getRandomProblem(
            @Parameter(description = "사용자 ID", required = true) @RequestParam Long userId,
            @Parameter(description = "단원(Chapter) ID", required = true) @RequestParam Long chapterId,
            @Parameter(description = "직전에 건너뛴 문제 ID (선택)") @RequestParam(required = false) Long lastSkippedProblemId
    ) {
        ProblemResponse response = problemService.getRandomUnsolvedProblem(userId, chapterId, lastSkippedProblemId);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "문제 제출 및 채점", description = "제출한 답안을 채점하고 정답 여부와 해설을 반환합니다.")
    @PostMapping("/{problemId}/submit")
    public ResponseEntity<ProblemSubmitResponse> submitProblem(
            @Parameter(description = "문제 ID", required = true) @PathVariable Long problemId,
            @Valid @RequestBody ProblemSubmitRequest request
    ) {
        ProblemSubmitResponse response = problemService.submitAnswer(problemId, request);
        return ResponseEntity.ok(response);
    }

    @Operation(summary = "풀었던 문제 상세 조회", description = "과거에 풀었던 문제의 상세 내용(채점 이력, 정답률, 해설)을 조회합니다.")
    @GetMapping("/{problemId}/history")
    public ResponseEntity<ProblemHistoryDetailResponse> getProblemHistory(
            @Parameter(description = "문제 ID", required = true) @PathVariable Long problemId,
            @Parameter(description = "사용자 ID", required = true) @RequestParam Long userId
    ) {
        ProblemHistoryDetailResponse response = problemService.getProblemHistory(userId, problemId);
        return ResponseEntity.ok(response);
    }
}
