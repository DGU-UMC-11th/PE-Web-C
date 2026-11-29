package com.umc.study.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.umc.study.domain.Favorite;
import com.umc.study.domain.Member;
import com.umc.study.dto.CreateMovieRecordRequest;
import com.umc.study.repository.FavoriteRepository;
import com.umc.study.repository.MemberRepository;
import com.umc.study.repository.RatingRepository;
import com.umc.study.util.JwtUtil;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * 선택 미션 — 트랜잭션이 진짜 되돌리는지 증명해요.
 *
 * POST /movie-records 는 평점을 먼저 저장한 뒤 즐겨찾기를 저장해요.
 * 즐겨찾기가 중복이라 실패하면, 앞서 저장한 평점도 "남지 않아야" 해요.
 *
 * ⚠️ 이 클래스에는 일부러 @Transactional 을 붙이지 않았어요.
 *    테스트에 @Transactional 을 붙이면 서비스의 트랜잭션이 테스트 트랜잭션에 "합쳐져요".
 *    그러면 rollback이 테스트가 끝날 때까지 미뤄져서,
 *    테스트 안에서 세어 본 평점 개수에는 실패한 INSERT가 그대로 보여요.
 *    = 롤백됐는지 아닌지를 확인할 수 없게 돼요.
 *    그래서 서비스가 진짜로 commit/rollback 하게 두고, 데이터는 손으로 치워요.
 */
@SpringBootTest
@AutoConfigureMockMvc
class MovieRecordApiTest {

    private static final Long MOVIE_ID = 550L;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RatingRepository ratingRepository;

    @Autowired
    private FavoriteRepository favoriteRepository;

    @Autowired
    private JwtUtil jwtUtil;

    private String authorizationHeader;

    @BeforeEach
    void setUp() {
        clear();

        Member member = memberRepository.save(Member.builder()
                .email("movie-record@umc.com")
                .password("$2a$10$abcdefghijklmnopqrstuv")
                .nickname("기록테스터")
                .build());

        authorizationHeader = "Bearer "
                + jwtUtil.createAccessToken(member.getMemberId(), member.getEmail());

        // given: 이 영화를 이미 즐겨찾기해 둔 상황
        favoriteRepository.save(Favorite.builder()
                .member(member)
                .movieId(MOVIE_ID)
                .build());
    }

    @AfterEach
    void tearDown() {
        clear();
    }

    // 자식(평점·즐겨찾기)이 회원을 참조하므로 자식부터 지워요.
    private void clear() {
        ratingRepository.deleteAll();
        favoriteRepository.deleteAll();
        memberRepository.deleteAll();
    }

    @Test
    @DisplayName("즐겨찾기가 중복이면 409 FAVORITE409_1을 응답하고, 평점도 저장되지 않는다")
    void createMovieRecordRollsBackRatingWhenFavoriteDuplicated() throws Exception {
        // 시작할 때 평점은 하나도 없어요.
        assertThat(ratingRepository.count()).isZero();

        // when: 이미 즐겨찾기한 영화에 addToFavorites: true 로 기록을 저장하면
        mockMvc.perform(post("/movie-records")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateMovieRecordRequest(MOVIE_ID, 5, "한 번에 저장", true))))
                // then 1: 409 FAVORITE409_1 로 실패해요
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.isSuccess").value(false))
                .andExpect(jsonPath("$.code").value("FAVORITE409_1"));

        // then 2: ★ 여기가 이 테스트의 핵심 ★
        // "예외가 났다"에서 멈추지 않고 "데이터가 남지 않았다"까지 확인해요.
        // 서비스는 평점을 먼저 INSERT 했지만, 즐겨찾기 제약 위반으로 트랜잭션이 되돌려져서
        // 평점도 사라져 있어야 해요.
        assertThat(ratingRepository.count())
                .as("트랜잭션이 되돌려졌다면 평점은 남아 있지 않아야 해요")
                .isZero();

        // 즐겨찾기는 원래 있던 1건 그대로예요. (새로 늘지 않았어요)
        assertThat(favoriteRepository.count()).isEqualTo(1);
    }

    @Test
    @DisplayName("즐겨찾기가 중복이 아니면 201과 평점·즐겨찾기를 함께 응답한다")
    void createMovieRecord() throws Exception {
        Long otherMovieId = 680L;

        mockMvc.perform(post("/movie-records")
                        .header(HttpHeaders.AUTHORIZATION, authorizationHeader)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new CreateMovieRecordRequest(otherMovieId, 4, "한 번에 저장", true))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.code").value("COMMON201"))
                .andExpect(jsonPath("$.result.rating.movieId").value(otherMovieId))
                .andExpect(jsonPath("$.result.favorite.movieId").value(otherMovieId));

        // 둘 다 저장됐어요. (평점 1건, 즐겨찾기는 기존 1건 + 새 1건)
        assertThat(ratingRepository.count()).isEqualTo(1);
        assertThat(favoriteRepository.count()).isEqualTo(2);
    }
}
