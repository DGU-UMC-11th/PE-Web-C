package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// addToFavorites가 false면 favorite은 null이에요.
public record MovieRecordResponse(
        @Schema(description = "저장된 평점")
        RatingResponse rating,

        @Schema(description = "저장된 즐겨찾기. addToFavorites가 false면 null이에요.")
        FavoriteResponse favorite
) {
}
