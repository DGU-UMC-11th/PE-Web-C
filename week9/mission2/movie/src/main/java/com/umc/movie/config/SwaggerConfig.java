// src/main/java/com/umc/movie/config/SwaggerConfig.java
package com.umc.movie.config;

import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.examples.Example;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Map;

@Configuration
public class SwaggerConfig {

    // 각 API에 @SecurityRequirement(name = "bearerAuth")로 연결할 때 쓰는 이름입니다.
    public static final String BEARER_AUTH = "bearerAuth";
    public static final String AUTH_FAILURE_RESPONSE = "#/components/responses/BearerAuthenticationFailure";

    @Bean
    public OpenAPI movieOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("영화 평점 서비스 API")
                        .description("UMC 11기 백엔드 워크북에서 만든 회원/평점/즐겨찾기 API 문서입니다.")
                        .version("v1"))
                // 자물쇠 버튼(Authorize)에 쓸 인증 방식을 등록합니다.
                // 여기서는 "이런 인증 방식이 있다"고 선언만 하고,
                // 실제로 어떤 API에 필요한지는 각 컨트롤러 메서드에서 지정합니다.
                .components(new Components()
                        .addSecuritySchemes(BEARER_AUTH, new SecurityScheme()
                                .type(SecurityScheme.Type.HTTP) // Authorization 헤더를 사용하는 방식
                                .scheme("bearer")               // "Bearer {토큰}" 형태
                                .bearerFormat("JWT"))         // 문서에 표시할 토큰 종류
                        .addResponses("BearerAuthenticationFailure", failureResponse(
                                "AUTH401_2 토큰 없음 · AUTH401_3 유효하지 않은 토큰 · AUTH401_4 만료된 토큰",
                                Map.of(
                                        "AUTH401_2", "로그인이 필요한 요청입니다.",
                                        "AUTH401_3", "유효하지 않은 토큰입니다.",
                                        "AUTH401_4", "토큰이 만료되었습니다. 다시 로그인해주세요."
                                )))
                        .addResponses("RatingValidationFailure", failureResponse(
                                "COMMON4001 평점 요청 값 검증 실패", Map.of("COMMON4001", "별점은 1점 이상이어야 합니다.")))
                        .addResponses("MemberValidationFailure", failureResponse(
                                "COMMON4001 닉네임 검증 실패", Map.of("COMMON4001", "닉네임을 입력해주세요.")))
                        .addResponses("NicknameFormatFailure", failureResponse("COMMON400", "닉네임은 2~12자여야 합니다."))
                        .addResponses("EmailFormatFailure", failureResponse("COMMON400", "올바른 이메일 형식이 아닙니다."))
                        .addResponses("MEMBER404_1", failureResponse("MEMBER404_1", "해당 회원을 찾을 수 없습니다."))
                        .addResponses("MEMBER409_1", failureResponse("MEMBER409_1", "이미 사용 중인 닉네임입니다."))
                        .addResponses("RATING403_1", failureResponse("RATING403_1", "본인이 작성한 평점만 수정하거나 삭제할 수 있습니다."))
                        .addResponses("RATING404_1", failureResponse("RATING404_1", "해당 평점을 찾을 수 없습니다."))
                        .addResponses("RATING409_1", failureResponse("RATING409_1", "이미 이 영화에 평점을 남기셨습니다."))
                        .addResponses("MovieRecordConflict", failureResponse(
                                "RATING409_1 이미 평점을 남긴 영화 · FAVORITE409_1 이미 즐겨찾기한 영화",
                                Map.of(
                                        "RATING409_1", "이미 이 영화에 평점을 남기셨습니다.",
                                        "FAVORITE409_1", "이미 이 영화를 즐겨찾기하셨습니다."
                                )))
                        .addResponses("FAVORITE404_1", failureResponse("FAVORITE404_1", "즐겨찾기한 영화를 찾을 수 없습니다.")));
    }

    private ApiResponse failureResponse(String code, String message) {
        return failureResponse(code + " " + message, Map.of(code, message));
    }

    private ApiResponse failureResponse(String description, Map<String, String> messages) {
        MediaType json = new MediaType();
        messages.forEach((code, message) -> json.addExamples(code, new Example().value(JsonNodeFactory.instance.objectNode()
                .put("isSuccess", false)
                .put("code", code)
                .put("message", message)
                .putNull("result"))));
        return new ApiResponse()
                .description(description)
                .content(new Content().addMediaType("application/json", json));
    }
}
