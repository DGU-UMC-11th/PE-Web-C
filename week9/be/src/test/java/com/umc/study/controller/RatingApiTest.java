package com.umc.study.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.umc.study.domain.Member;
import com.umc.study.dto.CreateRatingRequest;
import com.umc.study.repository.MemberRepository;
import com.umc.study.util.JwtUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 통합 테스트 — 진짜 HTTP 요청을 보내요.
 * 인터셉터(인증) → 검증 → 서비스 → DB 저장까지 전부 실제로 동작해요.
 *
 * DB는 src/test/resources/application.yaml 의 H2(메모리)를 써요.
 * @Transactional 덕분에 테스트가 끝나면 저장한 데이터가 되돌려져요.
 */
@SpringBootTest        // 진짜 서버를 띄우듯 모든 Bean을 올려요
@AutoConfigureMockMvc  // HTTP 요청을 흉내 내는 MockMvc를 준비해요
@Transactional         // 테스트가 끝나면 저장한 데이터를 되돌려요
class RatingApiTest {

    private static final Long MOVIE_ID = 550L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper; // 객체를 JSON 문자열로 바꿔줘요

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private String authorizationHeader;

    @BeforeEach
    void setUp() {
        // 로그인한 회원이 있어야 하므로 회원을 한 명 저장하고 토큰을 직접 발급해요.
        // 로그인 API를 거치지 않으니 password 값은 아무 문자열이어도 괜찮아요.
        Member member = memberRepository.save(Member.builder()
                .email("rating-api@umc.com")
                .password("$2a$10$abcdefghijklmnopqrstuv")
                .nickname("평점테스터")
                .build());

        authorizationHeader = "Bearer "
                + jwtUtil.createAccessToken(member.getMemberId(), member.getEmail());
    }

    @Test
    @DisplayName("토큰 없이 평점을 등록하면 401과 AUTH401_2를 응답한다")
    void createRatingWithoutToken() throws Exception {
        mockMvc.perform(post("/ratings")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateRatingRequest(MOVIE_ID, 5, "좋았어요"))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("AUTH401_2"))
                // 인증에서 막혔으니 평점은 저장되지 않았어야 해요.
                .andExpect(jsonPath("$.result").doesNotExist());
    }

    @Test
    @DisplayName("토큰을 담아 평점을 등록하면 201과 저장된 평점을 응답한다")
    void createRating() throws Exception {
        mockMvc.perform(post("/ratings")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateRatingRequest(MOVIE_ID, 5, "좋았어요"))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isSuccess").value(true))
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(MOVIE_ID))
                .andExpect(jsonPath("$.result.score").value(5))
                .andExpect(jsonPath("$.result.comment").value("좋았어요"))
                // 요청 본문에 memberId를 넣지 않았는데도 저장됐다는 건
                // 토큰에서 "누구인지"를 꺼내 썼다는 뜻이에요.
                .andExpect(jsonPath("$.result.ratingId").exists());
    }
}
