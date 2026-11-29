package com.umc.study.dto;

import com.umc.study.domain.Favorite;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record FavoriteResponse(
        @Schema(description = "즐겨찾기 ID", example = "1")
        Long favoriteId,

        @Schema(description = "TMDB 영화 ID. 해제할 때 경로에 넣는 값이에요.", example = "550")
        Long movieId,

        @Schema(description = "담은 시각", example = "2026-11-29T21:00:00")
        LocalDateTime createdAt
) {
    public static FavoriteResponse from(Favorite favorite) {
        return new FavoriteResponse(
                favorite.getFavoriteId(),
                favorite.getMovieId(),
                favorite.getCreatedAt()
        );
    }
}
