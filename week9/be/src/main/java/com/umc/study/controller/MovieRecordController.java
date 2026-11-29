package com.umc.study.controller;

import com.umc.study.annotation.LoginMember;
import com.umc.study.config.SwaggerConfig;
import com.umc.study.dto.ApiResponse;
import com.umc.study.dto.CreateMovieRecordRequest;
import com.umc.study.dto.MovieRecordResponse;
import com.umc.study.service.MovieRecordService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@Tag(name = "영화 기록", description = "평점과 즐겨찾기를 한 번에 저장하는 API (트랜잭션)")
public class MovieRecordController {

    private final MovieRecordService movieRecordService;

    @Operation(
            summary = "영화 기록 저장 — 평점 + 즐겨찾기 (토큰 필요)",
            description = """
                    평점과 즐겨찾기를 **하나의 트랜잭션**으로 함께 저장합니다.
                    `addToFavorites: false` 면 평점만 저장하고 응답의 `favorite`은 `null`입니다.

                    중간에 실패하면 앞서 저장하려던 평점도 **남지 않습니다.**
                    "평점은 들어갔는데 즐겨찾기는 안 들어간" 반쪽 상태가 생기지 않게 하려는 거예요.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 201 | COMMON201 | 저장 성공 |
                    | 400 | COMMON4001 | 별점이 1~5를 벗어났거나 addToFavorites가 없을 때 |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 404 | MEMBER404_1 | 토큰의 회원이 삭제됐을 때 |
                    | 409 | RATING409_1 | 이미 이 영화에 평점을 남겼을 때 |
                    | 409 | FAVORITE409_1 | 이미 이 영화를 즐겨찾기했을 때 (평점도 롤백됩니다) |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @PostMapping("/movie-records")
    public ResponseEntity<ApiResponse<MovieRecordResponse>> create(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @RequestBody @Valid CreateMovieRecordRequest request
    ) {
        MovieRecordResponse response = movieRecordService.create(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("영화 기록을 저장했습니다.", response));
    }
}
