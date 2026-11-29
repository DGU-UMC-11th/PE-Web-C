package com.umc.study.controller;

import com.umc.study.annotation.LoginMember;
import com.umc.study.config.SwaggerConfig;
import com.umc.study.dto.ApiResponse;
import com.umc.study.dto.EmailCheckResponse;
import com.umc.study.dto.MemberInfoResponse;
import com.umc.study.dto.MemberResponse;
import com.umc.study.dto.MemberUpdateRequest;
import com.umc.study.dto.NicknameCheckResponse;
import com.umc.study.dto.SignUpRequest;
import com.umc.study.service.MemberService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/members")
@Validated
@Tag(name = "회원", description = "회원가입과 내 정보 API")
public class MemberController {

    private final MemberService memberService;

    // 고정 경로(/me)는 변수 경로(/{...})보다 위에 둬야 me가 변수로 잡히지 않아요.
    @Operation(
            summary = "내 정보 조회 (토큰 필요)",
            description = """
                    토큰의 주인에 해당하는 회원 정보를 돌려줍니다. URL 어디에도 내가 누구인지 적지 않습니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 조회 성공 |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 401 | AUTH401_3 / AUTH401_4 | 토큰이 위조됐을 때 / 만료됐을 때 |
                    | 404 | MEMBER404_1 | 토큰의 회원이 삭제됐을 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @GetMapping("/me")
    public ResponseEntity<ApiResponse<MemberInfoResponse>> getMyInfo(@Parameter(hidden = true) @LoginMember Long memberId) {
        MemberInfoResponse response = memberService.getMyInfo(memberId);
        return ResponseEntity.ok(ApiResponse.ok("회원 정보를 조회했습니다.", response));
    }

    @Operation(
            summary = "내 정보 수정 (토큰 필요)",
            description = """
                    닉네임만 변경할 수 있습니다. 이메일과 비밀번호는 이 API로 바뀌지 않습니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 수정 성공 |
                    | 400 | COMMON4001 | 닉네임이 2~12자를 벗어났을 때 |
                    | 401 | AUTH401_2 | Authorization 헤더가 없을 때 |
                    | 404 | MEMBER404_1 | 토큰의 회원이 삭제됐을 때 |
                    | 409 | MEMBER409_1 | 다른 회원이 이미 쓰는 닉네임일 때 |
                    """
    )
    @SecurityRequirement(name = SwaggerConfig.BEARER_AUTH)
    @PatchMapping("/me")
    public ResponseEntity<ApiResponse<MemberInfoResponse>> updateMyInfo(
            @Parameter(hidden = true) @LoginMember Long memberId,
            @RequestBody @Valid MemberUpdateRequest request
    ) {
        MemberInfoResponse response = memberService.updateMyInfo(memberId, request);
        return ResponseEntity.ok(ApiResponse.ok("회원 정보를 수정했습니다.", response));
    }

    @Operation(
            summary = "닉네임 중복 확인 (토큰 불필요)",
            description = """
                    `available: true` 면 아직 쓸 수 있는 닉네임입니다. 회원가입 화면에서 가입 전에 부릅니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | - | 공통 형식으로 감싸지 않고 `{ "available": true }` 를 그대로 돌려줍니다 |
                    | 400 | COMMON4001 | 닉네임이 2~12자를 벗어났을 때 |
                    """
    )
    @GetMapping("/nickname/{nickname}")
    public NicknameCheckResponse checkNickname(
            @Parameter(description = "확인할 닉네임 (2~12자)", example = "영화조아")
            @PathVariable @Size(min = 2, max = 12, message = "닉네임은 2~12자로 입력해 주세요.") String nickname) {
        return memberService.checkNickname(nickname);
    }

    @Operation(
            summary = "이메일 중복 확인 (토큰 불필요)",
            description = """
                    `available: true` 면 아직 쓸 수 있는 이메일입니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | - | 공통 형식으로 감싸지 않고 `{ "available": true }` 를 그대로 돌려줍니다 |
                    | 400 | COMMON4001 | 이메일 형식이 아닐 때 |
                    """
    )
    @GetMapping("/email/{email}")
    public EmailCheckResponse checkEmail(
            @Parameter(description = "확인할 이메일", example = "challenger@umc.com")
            @PathVariable @Email(message = "이메일 형식이 올바르지 않습니다.") String email) {
        return memberService.checkEmail(email);
    }

    // 회원가입 — 성공하면 201 Created, 응답에 password는 절대 포함하지 않아요.
    @Operation(
            summary = "회원가입 (토큰 불필요)",
            description = """
                    이메일, 비밀번호, 닉네임으로 회원을 등록합니다. 토큰이 없어도 호출할 수 있는 공개 API입니다.
                    비밀번호는 bcrypt로 해시해서 저장하며, 응답에는 절대 포함되지 않습니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 201 | COMMON201 | 가입 성공 |
                    | 400 | COMMON4001 | 입력 규칙을 어겼을 때 (이메일 형식, 비밀번호 규칙, 닉네임 길이) |
                    | 409 | MEMBER4091 | 이미 가입된 이메일일 때 |
                    | 409 | MEMBER4092 | 이미 쓰는 닉네임일 때 |
                    """
    )
    @PostMapping
    public ResponseEntity<ApiResponse<MemberResponse>> signUp(@Valid @RequestBody SignUpRequest request) {
        MemberResponse response = memberService.signUp(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.created("회원가입에 성공했습니다.", response));
    }
}
