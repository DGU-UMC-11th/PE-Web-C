package com.umc.study.config;

import com.umc.study.interceptor.AuthInterceptor;
import com.umc.study.resolver.LoginMemberArgumentResolver;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.method.support.HandlerMethodArgumentResolver;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
@RequiredArgsConstructor
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final LoginMemberArgumentResolver loginMemberArgumentResolver;

    // "*" 로 열면 어떤 사이트에서든 우리 API를 부를 수 있어요. 쓰는 출처만 적어둬요.
    private static final String[] ALLOWED_ORIGINS = {
            "http://localhost:5173",
            "http://127.0.0.1:5173",
            // 9주차부터 프론트가 Next.js(기본 3000 포트)로 바뀌었어요.
            "http://localhost:3000",
            "http://127.0.0.1:3000"
    };

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins(ALLOWED_ORIGINS)
                .allowedMethods("GET", "POST", "PATCH", "DELETE", "OPTIONS")
                .allowedHeaders("*");
    }

    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                // 일단 모든 경로를 잠그고
                .addPathPatterns("/**")
                // 로그인 없이도 써야 하는 경로만 예외로 열어줘요.
                // "잠글 곳을 나열"하는 대신 "전부 잠그고 열 곳만 나열"하면,
                // 새 API를 만들며 깜빡해도 열리는 대신 잠긴 채로 남아요.
                .excludePathPatterns(
                        "/auth/**",              // 로그인
                        "/members",              // 회원가입 (POST /members)
                        "/members/nickname/**",  // 닉네임 중복 체크
                        "/members/email/**",     // 이메일 중복 체크
                        "/members/*/ratings",    // 유저별 평점 조회 (누구나 볼 수 있는 공개 목록)
                        "/books/**",             // 3·4주차 실습 API
                        "/rentals/**",           // 3·4주차 실습 API
                        "/health",               // ALB 헬스 체크 (잠그면 401이 나와서 모든 서버가 "비정상"이 돼요)
                        // 9주차: 문서 화면은 로그인 전에도 봐야 하니 열어줘요.
                        // /swagger-ui.html 로 들어가면 서버가 /swagger-ui/index.html 로 다시 보내는데,
                        // 두 주소는 서로 다른 경로라서 패턴 하나로는 둘 다 열리지 않아요.
                        "/swagger-ui.html",      // Swagger UI로 보내주는 주소
                        "/swagger-ui/**",        // Swagger UI 화면
                        "/v3/api-docs/**",       // Swagger UI가 읽어가는 API 문서(JSON)
                        "/error"                 // 스프링이 내부적으로 쓰는 경로
                );
    }

    @Override
    public void addArgumentResolvers(List<HandlerMethodArgumentResolver> resolvers) {
        resolvers.add(loginMemberArgumentResolver);
    }
}
