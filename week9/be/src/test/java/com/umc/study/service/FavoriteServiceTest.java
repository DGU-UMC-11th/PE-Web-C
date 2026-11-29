package com.umc.study.service;

import com.umc.study.domain.Favorite;
import com.umc.study.domain.Member;
import com.umc.study.dto.CreateFavoriteRequest;
import com.umc.study.dto.FavoriteResponse;
import com.umc.study.exception.ApiException;
import com.umc.study.repository.FavoriteRepository;
import com.umc.study.repository.MemberRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/**
 * 실습 4 — 단위 테스트: FavoriteService가 중복 즐겨찾기를 제대로 막는지.
 *
 * DB는 필요 없어요. Repository 자리에 가짜를 끼워 넣고
 * "이미 즐겨찾기한 상태"라고 알려주기만 하면 돼요. MySQL이 꺼져 있어도 돌아갑니다.
 */
@ExtendWith(MockitoExtension.class)
class FavoriteServiceTest {

    private static final Long MEMBER_ID = 1L;
    private static final Long MOVIE_ID = 550L;

    @Mock
    private FavoriteRepository favoriteRepository; // 진짜 DB 대신 들어가는 가짜 Repository

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private FavoriteService favoriteService; // 위의 가짜 두 개를 주입받은 진짜 Service

    private Member member;

    @BeforeEach
    void setUp() {
        member = Member.builder()
                .email("challenger@umc.com")
                .password("암호화된비밀번호")
                .nickname("영화조아")
                .build();
        // memberId는 DB가 넣어주는 값이라 setter가 없어요. 단위 테스트에서는 직접 심어줘요.
        ReflectionTestUtils.setField(member, "memberId", MEMBER_ID);
    }

    @Test
    @DisplayName("아직 즐겨찾기하지 않은 영화면 즐겨찾기를 저장한다")
    void createFavorite() {
        // given: 회원은 존재하고, 아직 이 영화를 즐겨찾기하지 않은 상황
        given(memberRepository.findById(MEMBER_ID)).willReturn(Optional.of(member));
        given(favoriteRepository.existsByMember_MemberIdAndMovieId(MEMBER_ID, MOVIE_ID))
                .willReturn(false);
        given(favoriteRepository.save(any(Favorite.class)))
                .willReturn(Favorite.builder().member(member).movieId(MOVIE_ID).build());

        // when: 즐겨찾기를 등록하면
        FavoriteResponse response = favoriteService.create(MEMBER_ID, new CreateFavoriteRequest(MOVIE_ID));

        // then: 저장된 영화 ID가 응답에 담기고, 저장이 실제로 호출된다
        assertThat(response.movieId()).isEqualTo(MOVIE_ID);
        verify(favoriteRepository).save(any(Favorite.class));
    }

    @Test
    @DisplayName("이미 즐겨찾기한 영화면 409 FAVORITE409_1을 던지고 저장하지 않는다")
    void createFavoriteWhenDuplicated() {
        // given: 같은 회원이 같은 영화를 이미 즐겨찾기해 둔 상황
        given(memberRepository.findById(MEMBER_ID)).willReturn(Optional.of(member));
        given(favoriteRepository.existsByMember_MemberIdAndMovieId(MEMBER_ID, MOVIE_ID))
                .willReturn(true);

        // when & then: 예외가 나고, 저장은 시도조차 하지 않는다
        ApiException exception = assertThrows(ApiException.class,
                () -> favoriteService.create(MEMBER_ID, new CreateFavoriteRequest(MOVIE_ID)));

        assertThat(exception.getStatus()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(exception.getCode()).isEqualTo("FAVORITE409_1");
        assertThat(exception.getMessage()).isEqualTo("이미 이 영화를 즐겨찾기하셨습니다.");
        verify(favoriteRepository, never()).save(any(Favorite.class));
    }
}
