package com.umc.study.controller;

import com.umc.study.annotation.LoginMember;
import com.umc.study.config.SwaggerConfig;
import com.umc.study.dto.ApiResponse;
import com.umc.study.dto.CreateRatingRequest;
import com.umc.study.dto.RatingResponse;
import com.umc.study.dto.UpdateRatingRequest;
import com.umc.study.service.RatingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 클래스 레벨 @RequestMapping("/members")를 뺐어요.
// 평점 API가 이제 /ratings 로 나가기 때문이에요.
@RestController
@RequiredArgsConstructor
@Validated
@Tag(name = "평점", description = "영화 평점 등록·수정·삭제와 유저별 평점 조회 API")
public class RatingController {

    private final RatingService ratingService;

    // 5주차에 만든 유저별 평점 조회예요. 공개 API라 토큰을 받지 않아요.
    // 클래스 매핑이 없어진 만큼 전체 경로를 적어줘요.
    @Operation(
            summary = "유저별 평점 조회 (토큰 불필요)",
            description = """
                    특정 회원이 남긴 평점 목록을 최신순으로 돌려줍니다. 누구나 볼 수 있는 공개 목록입니다.
                    `page`와 `size`를 **둘 다** 주면 페이지 단위로, 하나라도 빠지면 전체를 돌려줍니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | - | 공통 형식으로 감싸지 않고 배열을 그대로 돌려줍니다 (빈 배열도 정상) |
                    | 400 | COMMON4001 | page가 0 미만이거나 size가 1 미만일 때 |
                    | 404 | MEMBER404_1 | 그런 회원이 없을 때 |
                    """
    )
    @GetMapping("/members/{memberId}/ratings")
    public List<RatingResponse> getMemberRatings(
            @Parameter(description = "평점을 조회할 회원 ID", example = "1")
            @PathVariable Long memberId,
            @Parameter(description = "0부터 시작하는 페이지 번호 (size와 함께 주세요)", example = "0")
            @RequestParam(required = false) @Min(value = 0, message = "page는 0 이상이어야 해요.") Integer page,
            @Parameter(description = "한 페이지에 담을 개수 (page와 함께 주세요)", example = "10")
            @RequestParam(required = false) @Min(value = 1, message = "size는 1 이상이어야 해요.") Integer size) {
        return ratingService.getRatingsByMember(memberId, page, size);
    }

    // 경로에서 /members/{memberId}가 통째로 사라졌어요.
    // 값을 받지 않는 것이 곧 그 값을 조작당하지 않는 방법이에요.
    @Operation(
            summary = "평점 등록 (토큰 필요)",
            description = """
                    로그인한 회원이 한 영화에 별점과 후기를 남깁니다.
                    `memberId`는 요청 본문에 넣지 않습니다 — 토큰에서 꺼내기 때문에 남의 이름으로 쓸 수 없습니다.
                    한 회원은 한 영화에 평점을 하나만 남길 수 있습니다. (DB 복합 UNIQUE 제약)

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 201 | COMMON201 | 등록 성공 |
                    | 400 | COMMON4001 | 별점이 1~5를 벗어났거나 영화 ID가 없을 때 |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 401 | AUTH401_3 / AUTH401_4 | 토큰이 위조됐을 때 / 만료됐을 때 |
                    | 404 | MEMBER404_1 | 토큰의 회원이 삭제됐을 때 |
                    | 409 | RATING409_1 | 이미 이 영화에 평점을 남겼을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @PostMapping("/ratings")
    public ResponseEntity<ApiResponse<RatingResponse>> create(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @RequestBody @Valid CreateRatingRequest request
    ) {
        RatingResponse response = ratingService.create(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("평점을 등록했습니다.", response));
    }

    @Operation(
            summary = "평점 수정 (토큰 필요)",
            description = """
                    내가 남긴 평점의 별점과 후기를 바꿉니다. 영화는 바꿀 수 없습니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 수정 성공 |
                    | 400 | COMMON4001 | 별점이 1~5를 벗어났을 때 |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 403 | RATING403_1 | 남이 쓴 평점을 수정하려 했을 때 |
                    | 404 | RATING404_1 | 그런 평점이 없을 때 |

                    404를 403보다 먼저 확인합니다. 없는 평점에 403을 주면
                    "그 번호의 평점은 존재한다"는 사실을 알려주는 셈이기 때문입니다.
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @PatchMapping("/ratings/{ratingId}")
    public ResponseEntity<ApiResponse<RatingResponse>> update(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @Parameter(description = "수정할 평점 ID", example = "1")
            @PathVariable Long ratingId,
            @RequestBody @Valid UpdateRatingRequest request
    ) {
        RatingResponse response = ratingService.update(memberId, ratingId, request);
        return ResponseEntity.ok(ApiResponse.ok("평점을 수정했습니다.", response));
    }

    // 204는 "본문 없음"이라 공통 응답 형식을 실을 수 없어서 200으로 맞추고 result를 null로 둬요.
    @Operation(
            summary = "평점 삭제 (토큰 필요)",
            description = """
                    내가 남긴 평점을 지웁니다. 204가 아니라 **200 + `result: null`** 로 응답합니다.
                    204는 본문이 없는 상태 코드라서 공통 응답 형식을 실을 수 없기 때문입니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 삭제 성공 (`result: null`) |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 403 | RATING403_1 | 남이 쓴 평점을 지우려 했을 때 |
                    | 404 | RATING404_1 | 그런 평점이 없을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @DeleteMapping("/ratings/{ratingId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @Parameter(description = "삭제할 평점 ID", example = "1")
            @PathVariable Long ratingId
    ) {
        ratingService.delete(memberId, ratingId);
        return ResponseEntity.ok(ApiResponse.ok("평점을 삭제했습니다.", null));
    }
}
