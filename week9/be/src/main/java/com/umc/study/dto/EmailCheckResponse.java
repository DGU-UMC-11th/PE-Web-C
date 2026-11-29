package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record EmailCheckResponse(
        @Schema(description = "true면 아직 쓸 수 있는 이메일이에요.", example = "true")
        boolean available
) {
}
