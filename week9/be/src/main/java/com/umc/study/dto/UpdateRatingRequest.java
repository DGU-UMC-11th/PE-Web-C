package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

// movieId가 없어요. 어떤 영화의 평점인지는 바꿀 수 없고, 별점과 후기만 바꿔요.
public record UpdateRatingRequest(
        @Schema(description = "새 별점 (1~5, 필수)", example = "4")
        @NotNull(message = "별점을 입력해주세요.")
        @Min(value = 1, message = "별점은 1점 이상이어야 합니다.")
        @Max(value = 5, message = "별점은 5점 이하여야 합니다.")
        Integer score,

        @Schema(description = "새 후기 (선택, 500자 이하)", example = "다시 보니 또 다르네요.")
        @Size(max = 500, message = "후기는 500자 이하로 입력해주세요.")
        String comment
) {
}
