package com.umc.study.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// 성공이든 실패든 화면이 같은 모양으로 읽을 수 있도록 응답을 하나로 통일해요.
@Schema(description = "모든 API가 공통으로 쓰는 응답 껍데기")
public record ApiResponse<T>(
        @Schema(description = "성공 여부", example = "true")
        boolean isSuccess,

        @Schema(description = "결과 코드. 성공은 COMMON200/COMMON201, 실패는 각 API 문서의 표를 보세요.", example = "COMMON200")
        String code,

        @Schema(description = "사람이 읽는 설명", example = "요청에 성공했습니다.")
        String message,

        @Schema(description = "실제 데이터. 실패하면 null입니다.")
        T result
) {

    public static <T> ApiResponse<T> ok(String message, T result) {
        return new ApiResponse<>(true, "COMMON200", message, result);
    }

    public static <T> ApiResponse<T> created(String message, T result) {
        return new ApiResponse<>(true, "COMMON201", message, result);
    }

    public static ApiResponse<Void> failure(String code, String message) {
        return new ApiResponse<>(false, code, message, null);
    }
}
