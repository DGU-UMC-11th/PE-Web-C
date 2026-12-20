
package com.umc.movie.controller;

import com.umc.movie.dto.ApiResponse;
import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.RatingResponse;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.interceptor.AuthInterceptor;
import com.umc.movie.service.RatingService;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(
        name = "평점",
        description = "영화 평점 등록, 조회, 수정 및 삭제 API"
)
@RestController
@RequiredArgsConstructor
public class RatingController {

    private final RatingService ratingService;

    // 회원별 평점 조회 (공개 API)
    @Operation(
            summary = "회원별 평점 목록 조회",
            description = "특정 회원이 작성한 평점을 페이지 단위로 조회합니다. 인증 없이 이용할 수 있습니다."
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 페이지 요청"
            )
    })
    @GetMapping("/members/{memberId}/ratings")
    public Page<RatingResponse> getMemberRatings(
            @Parameter(description = "조회할 회원 ID", example = "1")
            @PathVariable Long memberId,

            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "페이지 크기", example = "10")
            @RequestParam(defaultValue = "10") int size
    ) {
        return ratingService.getRatingsByMember(memberId, page, size);
    }

    // 내 평점 조회 (JWT 인증)
    @Operation(
            summary = "내 평점 목록 조회",
            description = "로그인한 회원이 자신이 작성한 평점 목록을 조회합니다.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "조회 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            )
    })
    @GetMapping("/ratings/me")
    public ResponseEntity<ApiResponse<Page<RatingResponse>>> getMyRatings(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,

            @Parameter(description = "페이지 번호 (0부터 시작)", example = "0")
            @RequestParam(defaultValue = "0") int page,

            @Parameter(description = "페이지 크기", example = "100")
            @RequestParam(defaultValue = "100") int size
    ) {
        Page<RatingResponse> response =
                ratingService.getRatingsByMember(memberId, page, size);

        return ResponseEntity.ok(
                ApiResponse.ok("내 평점 목록을 조회했습니다.", response)
        );
    }

    // 평점 등록 (JWT 인증)
    @Operation(
            summary = "영화 평점 등록",
            description = "로그인한 회원이 영화에 평점과 한줄평을 등록합니다. 동일 영화에는 중복 등록할 수 없습니다.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "201",
                    description = "평점 등록 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "중복 평점 등록"
            )
    })
    @PostMapping("/ratings")
    public ResponseEntity<ApiResponse<RatingResponse>> createRating(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,
            @Valid @RequestBody CreateRatingRequest request
    ) {
        RatingResponse response =
                ratingService.createRating(memberId, request);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created(
                        "평점 등록에 성공했습니다.",
                        response
                ));
    }

    // 평점 수정 (JWT 인증)
    @Operation(
            summary = "영화 평점 수정",
            description = "로그인한 회원이 자신이 작성한 평점과 한줄평을 수정합니다.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "평점 수정 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "잘못된 요청 데이터"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "다른 회원이 작성한 평점"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "평점을 찾을 수 없음"
            )
    })
    @PatchMapping("/ratings/{ratingId}")
    public ResponseEntity<ApiResponse<RatingResponse>> updateRating(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,

            @Parameter(description = "수정할 평점 ID", example = "1")
            @PathVariable Long ratingId,

            @Valid @RequestBody UpdateRatingRequest request
    ) {
        RatingResponse response =
                ratingService.updateRating(memberId, ratingId, request);

        return ResponseEntity.ok(
                ApiResponse.ok(
                        "평점 수정에 성공했습니다.",
                        response
                )
        );
    }

    // 평점 삭제 (JWT 인증)
    @Operation(
            summary = "영화 평점 삭제",
            description = "로그인한 회원이 자신이 작성한 평점을 삭제합니다.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses({
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "평점 삭제 성공"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "인증 실패"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "다른 회원이 작성한 평점"
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "평점을 찾을 수 없음"
            )
    })
    @DeleteMapping("/ratings/{ratingId}")
    public ResponseEntity<ApiResponse<Void>> deleteRating(
            @RequestAttribute(AuthInterceptor.MEMBER_ID) Long memberId,

            @Parameter(description = "삭제할 평점 ID", example = "1")
            @PathVariable Long ratingId
    ) {
        ratingService.deleteRating(memberId, ratingId);

        return ResponseEntity.ok(
                ApiResponse.ok("평점을 삭제했습니다.", null)
        );
    }
}
