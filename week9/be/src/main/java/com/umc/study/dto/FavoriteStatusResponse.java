package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// 즐겨찾기하지 않은 것은 오류가 아니라 정상 상태예요. 그래서 200 + isFavorite: false 로 응답해요.
public record FavoriteStatusResponse(
        @Schema(description = "이 영화를 내가 즐겨찾기했는지. 담지 않았어도 오류가 아니라 false예요.", example = "true")
        boolean isFavorite
) {
}
