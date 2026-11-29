package com.umc.study.controller;

import com.umc.study.dto.ApiResponse;
import com.umc.study.dto.LoginRequest;
import com.umc.study.dto.LoginResponse;
import com.umc.study.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * @Tag 는 컨트롤러 단위의 묶음 이름, @Operation 은 메서드 하나의 설명이에요.
 *
 * 실패 응답은 @ApiResponse 애너테이션 대신 description에 표로 적었어요.
 * swagger의 @ApiResponse 와 우리 공통 응답 DTO의 이름(ApiResponse)이 같아서
 * 한 파일에서 둘을 함께 쓰면 매번 패키지를 전부 적어야 해서 읽기 어려워져요.
 */
@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
@Tag(name = "인증", description = "로그인과 토큰 발급 API")
public class AuthController {

    private final AuthService authService;

    @Operation(
            summary = "이메일 로그인 (토큰 불필요)",
            description = """
                    이메일과 비밀번호로 로그인하고 Access Token을 발급받습니다.
                    발급받은 토큰은 오른쪽 위 **Authorize** 버튼에 넣어두면 자물쇠가 달린 API에 자동으로 실립니다.

                    | 상태 | code | 언제 |
                    | --- | --- | --- |
                    | 200 | COMMON200 | 로그인 성공 |
                    | 400 | COMMON4001 | 이메일 형식이 틀렸거나 값이 비었을 때 |
                    | 401 | AUTH401_1 | 이메일이 없거나 비밀번호가 다를 때 |
                    """
    )
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponse>> login(@RequestBody @Valid LoginRequest request) {
        LoginResponse response = authService.login(request);
        return ResponseEntity.ok(ApiResponse.ok("로그인에 성공했습니다.", response));
    }
}
