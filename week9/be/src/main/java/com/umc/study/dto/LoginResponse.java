package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;

public record LoginResponse(
        @Schema(description = "로그인한 회원의 닉네임", example = "영화조아")
        String nickname,

        @Schema(description = "자물쇠가 달린 API에 쓸 Access Token. Authorize 버튼에 이 값을 넣으세요.",
                example = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiIxIn0.xxxxx")
        String accessToken
) {
}
