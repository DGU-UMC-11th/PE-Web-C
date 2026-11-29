package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// available = true 면 아직 쓸 수 있는 닉네임이에요.
public record NicknameCheckResponse(
        @Schema(description = "true면 아직 쓸 수 있는 닉네임이에요.", example = "true")
        boolean available
) {
}
