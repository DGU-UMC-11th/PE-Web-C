package com.umc.study.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.umc.study.domain.Favorite;
import com.umc.study.domain.Member;
import com.umc.study.dto.CreateFavoriteRequest;
import com.umc.study.repository.FavoriteRepository;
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

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 실습 5 — 통합 테스트: 즐겨찾기 API의 전체 흐름.
 *
 * 진짜 HTTP 요청을 보내서 인터셉터(인증) → 검증 → 서비스 → DB 저장까지 전부 실제로 돌려요.
 * 개발용 MySQL이 아니라 테스트 전용 H2(메모리)를 쓰고, @Transactional 로 끝나면 되돌려요.
 */
@SpringBootTest        // 진짜 서버를 띄우듯 모든 Bean을 올려요
@AutoConfigureMockMvc  // HTTP 요청을 흉내 내는 MockMvc를 준비해요
@Transactional         // 테스트가 끝나면 저장한 데이터를 되돌려요
class FavoriteApiTest {

    private static final Long MOVIE_ID = 550L;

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
        // 로그인한 회원이 있어야 하므로 회원을 한 명 저장하고 토큰을 직접 발급해요.
        // 로그인 API를 거치지 않으니 password 값은 아무 문자열이어도 괜찮아요.
        member = memberRepository.save(Member.builder()
                .email("favorite-api@umc.com")
                .password("$2a$10$abcdefghijklmnopqrstuv")
                .nickname("즐겨찾기테스터")
                .build());

        authorizationHeader = "Bearer "
                + jwtUtil.createAccessToken(member.getMemberId(), member.getEmail());
    }

    @Test
    @DisplayName("토큰 없이 즐겨찾기를 등록하면 401과 AUTH401_2를 응답한다")
    void createFavoriteWithoutToken() throws Exception {
        mockMvc.perform(post("/favorites")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateFavoriteRequest(MOVIE_ID))))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("AUTH401_2"));
    }

    @Test
    @DisplayName("토큰을 담아 즐겨찾기를 등록하면 201과 저장된 영화 ID를 응답한다")
    void createFavorite() throws Exception {
        mockMvc.perform(post("/favorites")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateFavoriteRequest(MOVIE_ID))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.movieId").value(MOVIE_ID));
    }

    @Test
    @DisplayName("이미 즐겨찾기한 영화를 다시 등록하면 409와 FAVORITE409_1을 응답한다")
    void createFavoriteWhenDuplicated() throws Exception {
        favoriteRepository.save(Favorite.builder().member(member).movieId(MOVIE_ID).build());

        mockMvc.perform(post("/favorites")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateFavoriteRequest(MOVIE_ID))))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));
    }

    @Test
    @DisplayName("즐겨찾기 여부 조회는 담지 않은 영화도 오류가 아니라 200 isFavorite:false를 응답한다")
    void getFavoriteStatus() throws Exception {
        // 담지 않은 영화 → false
        mockMvc.perform(get("/favorites/{movieId}", MOVIE_ID)
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value("COMMON200"))
                .andExpect(jsonPath("$.result.isFavorite").value(false));

        // 담은 뒤 → true
        favoriteRepository.save(Favorite.builder().member(member).movieId(MOVIE_ID).build());

        mockMvc.perform(get("/favorites/{movieId}", MOVIE_ID)
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result.isFavorite").value(true));
    }
}
