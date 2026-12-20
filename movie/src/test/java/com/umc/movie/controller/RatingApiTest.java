package com.umc.movie.controller;

import com.umc.movie.entity.Member;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.util.JwtUtil;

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

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class RatingApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private Member member;
    private String authorizationHeader;

    @BeforeEach
    void setUp() {

        // given: 테스트용 회원 생성
        member = memberRepository.save(
                Member.builder()
                        .email("rating-test@umc.com")
                        .password("$2a$10$abcdefghijklmnopqrstuv")
                        .nickname("평점테스터")
                        .build()
        );

        // 테스트용 회원의 JWT 발급
        authorizationHeader = "Bearer " +
                jwtUtil.createAccessToken(
                        member.getMemberId(),
                        member.getEmail()
                );
    }

    @Test
    @DisplayName("토큰 없이 평점을 등록하면 401과 AUTH401_2를 반환한다")
    void createRatingWithoutToken() throws Exception {

        // given
        String requestBody = """
                {
                    "movieId": 550,
                    "score": 5,
                    "comment": "정말 재미있는 영화입니다."
                }
                """;

        // when & then
        mockMvc.perform(
                        post("/ratings")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("AUTH401_2"));
    }

    @Test
    @DisplayName("정상 토큰으로 평점을 등록하면 201과 영화 ID를 반환한다")
    void createRatingSuccessfully() throws Exception {

        // given
        String requestBody = """
                {
                    "movieId": 550,
                    "score": 5,
                    "comment": "정말 재미있는 영화입니다."
                }
                """;

        // when & then
        mockMvc.perform(
                        post("/ratings")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        authorizationHeader
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(requestBody)
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.isSuccess").value(true))
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(550))
                .andExpect(jsonPath("$.result.score").value(5))
                .andExpect(
                        jsonPath("$.result.comment")
                                .value("정말 재미있는 영화입니다.")
                );
    }
}
