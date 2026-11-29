package com.umc.movie.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.umc.movie.dto.CreateFavoriteRequest;
import com.umc.movie.entity.Favorite;
import com.umc.movie.entity.Member;
import com.umc.movie.repository.FavoriteRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class  FavoriteApiTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private Member member;
    private String authorizationHeader;

    @BeforeEach
    void setUp() {
        // given: 테스트용 회원 생성
        member = memberRepository.save(
                Member.builder()
                        .email("challenger@umc.com")
                        .password("$2a$10$abcdefghijklmnopqrstuv")
                        .nickname("영화조아")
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
    @DisplayName("토큰 없이 즐겨찾기를 등록하면 401과 AUTH401_2를 반환한다")
    void createFavoriteWithoutToken() throws Exception {

        // when & then
        mockMvc.perform(
                        post("/favorites")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                new CreateFavoriteRequest(550L)
                                        )
                                )
                )
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("AUTH401_2"));
    }

    @Test
    @DisplayName("정상 토큰으로 즐겨찾기를 등록하면 201과 영화 ID를 반환한다")
    void createFavorite() throws Exception {

        // when & then
        mockMvc.perform(
                        post("/favorites")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        authorizationHeader
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                new CreateFavoriteRequest(550L)
                                        )
                                )
                )
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(550));
    }

    @Test
    @DisplayName("이미 즐겨찾기한 영화를 등록하면 409와 FAVORITE409_1을 반환한다")
    void createFavoriteWhenDuplicated() throws Exception {

        // given: 이미 즐겨찾기한 영화 저장
        favoriteRepository.save(
                Favorite.builder()
                        .member(member)
                        .movieId(550L)
                        .build()
        );

        // when & then
        mockMvc.perform(
                        post("/favorites")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        authorizationHeader
                                )
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(
                                        objectMapper.writeValueAsString(
                                                new CreateFavoriteRequest(550L)
                                        )
                                )
                )
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));
    }

    @Test
    @DisplayName("즐겨찾기하지 않은 영화를 조회하면 200과 false를 반환한다")
    void getFavoriteStatus() throws Exception {

        // when & then
        mockMvc.perform(
                        get("/favorites/550")
                                .header(
                                        HttpHeaders.AUTHORIZATION,
                                        authorizationHeader
                                )
                )
                .andExpect(status().isOk())
                .andExpect(
                        jsonPath("$.result.isFavorite").value(false)
                );
    }

    @Test
    @DisplayName("Swagger API 문서는 토큰 없이 조회할 수 있다")
    void apiDocsIsPublic() throws Exception {

        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk());
    }
}
