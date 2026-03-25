package com.teamsky.domain.problem.enums;

public enum ScoringStatus {
    CORRECT,     // 정답 (모두 맞춤)
    PARTIAL,     // 부분 정답 (하나는 맞춤, 또는 오답 포함하여 일부 맞춤)
    INCORRECT    // 오답 (아예 안 겹침)
}
