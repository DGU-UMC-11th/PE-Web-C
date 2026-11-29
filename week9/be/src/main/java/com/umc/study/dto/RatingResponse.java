package com.umc.study.dto;

import com.umc.study.domain.Rating;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record RatingResponse(
        @Schema(description = "평점 ID. 수정·삭제할 때 경로에 넣는 값이에요.", example = "1")
        Long ratingId,

        @Schema(description = "TMDB 영화 ID", example = "550")
        Long movieId,

        @Schema(description = "별점 (1~5)", example = "5")
        Integer score,

        @Schema(description = "후기. 남기지 않았으면 null이에요.", example = "생각할 거리가 많은 영화였어요.")
        String comment,

        @Schema(description = "등록 시각", example = "2026-11-29T21:00:00")
        LocalDateTime createdAt,

        @Schema(description = "마지막 수정 시각", example = "2026-11-29T21:10:00")
        LocalDateTime updatedAt
) {
    public static RatingResponse from(Rating rating) {
        return new RatingResponse(
                rating.getRatingId(),
                rating.getMovieId(),
                rating.getScore(),
                rating.getComment(),
                rating.getCreatedAt(),
                rating.getUpdatedAt()
        );
    }
}
