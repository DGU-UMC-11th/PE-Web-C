package com.umc.study.controller;

import com.umc.study.annotation.LoginMember;
import com.umc.study.config.SwaggerConfig;
import com.umc.study.dto.ApiResponse;
import com.umc.study.dto.CreateFavoriteRequest;
import com.umc.study.dto.FavoriteResponse;
import com.umc.study.dto.FavoriteStatusResponse;
import com.umc.study.service.FavoriteService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

// 요청 어디에도 memberId가 없어요. 토큰이 알려줍니다.
@RestController
@RequiredArgsConstructor
@RequestMapping("/favorites")
@Tag(name = "즐겨찾기", description = "영화 즐겨찾기 등록·조회·해제 API (모두 토큰 필요)")
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(
            summary = "즐겨찾기 등록 (토큰 필요)",
            description = """
                    로그인한 회원이 영화 하나를 즐겨찾기에 담습니다.
                    요청 본문에 `movieId` 하나만 넣습니다 — 누구의 즐겨찾기인지는 토큰이 알려줍니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 201 | COMMON201 | 등록 성공 |
                    | 400 | COMMON4001 | movieId가 없거나 양수가 아닐 때 |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 401 | AUTH401_3 / AUTH401_4 | 토큰이 위조됐을 때 / 만료됐을 때 |
                    | 404 | MEMBER404_1 | 토큰의 회원이 삭제됐을 때 |
                    | 409 | FAVORITE409_1 | 이미 이 영화를 즐겨찾기했을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @PostMapping
    public ResponseEntity<ApiResponse<FavoriteResponse>> create(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @RequestBody @Valid CreateFavoriteRequest request
    ) {
        FavoriteResponse response = favoriteService.create(memberId, request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("즐겨찾기를 등록했습니다.", response));
    }

    @Operation(
            summary = "내 즐겨찾기 목록 조회 (토큰 필요)",
            description = """
                    내가 담은 영화를 최신순으로 돌려줍니다.
                    아직 담은 영화가 없으면 오류가 아니라 **빈 배열**입니다.
                    `movieId`만 저장하므로 제목·포스터는 프론트가 TMDB에서 가져옵니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 조회 성공 (빈 배열도 정상) |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @GetMapping
    public ResponseEntity<ApiResponse<List<FavoriteResponse>>> getMyFavorites(@Parameter(hidden = true) @LoginMember Long memberId) {
        return ResponseEntity.ok(
                ApiResponse.ok("내 즐겨찾기 목록을 조회했습니다.", favoriteService.getMyFavorites(memberId)));
    }

    @Operation(
            summary = "즐겨찾기 여부 조회 (토큰 필요)",
            description = """
                    이 영화를 내가 즐겨찾기했는지만 확인합니다. 상세 화면의 버튼 상태를 정할 때 씁니다.
                    담지 않은 영화는 오류가 아니라 **200 + `isFavorite: false`** 입니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 조회 성공 (`isFavorite: true` 또는 `false`) |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @GetMapping("/{movieId}")
    public ResponseEntity<ApiResponse<FavoriteStatusResponse>> getStatus(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @Parameter(description = "확인할 TMDB 영화 ID", example = "550")
            @PathVariable Long movieId
    ) {
        return ResponseEntity.ok(
                ApiResponse.ok("즐겨찾기 여부를 조회했습니다.", favoriteService.getStatus(memberId, movieId)));
    }

    // 삭제도 공통 응답 형식을 유지하려고 204 대신 200 + result: null 을 써요.
    @Operation(
            summary = "즐겨찾기 해제 (토큰 필요)",
            description = """
                    경로에 넣는 값은 `favoriteId`가 아니라 **`movieId`** 입니다.
                    프론트는 지금 보고 있는 영화의 ID만 알면 되고, 즐겨찾기 행의 번호를 따로 들고 있을 필요가 없습니다.
                    삭제도 204가 아니라 **200 + `result: null`** 로 응답합니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 해제 성공 (`result: null`) |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 404 | FAVORITE404_1 | 즐겨찾기하지 않은 영화를 해제하려 했을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @DeleteMapping("/{movieId}")
    public ResponseEntity<ApiResponse<Void>> delete(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @Parameter(description = "해제할 TMDB 영화 ID", example = "550")
            @PathVariable Long movieId
    ) {
        favoriteService.delete(memberId, movieId);
        return ResponseEntity.ok(ApiResponse.ok("즐겨찾기를 해제했습니다.", null));
    }
}
