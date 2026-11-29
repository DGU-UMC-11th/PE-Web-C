package com.umc.study.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * 문서의 표지(제목·설명·버전)와 인증 방식을 설정해요.
 *
 * 라이브러리가 컨트롤러의 URL·Method와 DTO 필드를 읽어가므로,
 * 이 파일만 있으면 15개 API가 이미 문서에 전부 나타나요.
 * 우리가 손으로 적어줄 것은 "무엇을 하는 API인지"와 "토큰이 필요한지"예요.
 *
 * 문서 화면: http://localhost:8080/swagger-ui.html
 * 그 화면이 읽어가는 JSON: http://localhost:8080/v3/api-docs
 */
@Configuration
public class SwaggerConfig {

    // 각 API에 @SecurityRequirement(name = BEARER_AUTH)로 연결할 때 쓰는 이름이에요.
    public static final String BEARER_AUTH = "bearerAuth";

    @Bean
    public OpenAPI movieOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("영화 평점 서비스 API")
                        .description("""
                                UMC 11기 백엔드 워크북에서 만든 회원/평점/즐겨찾기 API 문서입니다.

                                - 모든 응답은 `{ isSuccess, code, message, result }` 형식입니다.
                                - 자물쇠가 달린 API는 오른쪽 위 **Authorize** 버튼에 Access Token을 넣어야 호출됩니다.
                                - 토큰은 `POST /auth/login` 으로 발급받습니다.
                                """)
                        .version("v1"))
                // 여기서는 "이런 인증 방식이 있다"고 선언만 하고,
                // 실제로 어떤 API에 필요한지는 각 컨트롤러 메서드에서 지정해요.
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP) // Authorization 헤더를 사용하는 방식
                                .scheme("bearer")               // "Bearer {토큰}" 형태
                                .bearerFormat("JWT")));         // 문서에 표시할 토큰 종류
    }
}
