package com.umc.study.service;

import com.umc.study.domain.Member;
import com.umc.study.domain.Rating;
import com.umc.study.dto.CreateRatingRequest;
import com.umc.study.dto.UpdateRatingRequest;
import com.umc.study.exception.ApiException;
import com.umc.study.repository.MemberRepository;
import com.umc.study.repository.RatingRepository;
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
 * 단위 테스트 — RatingService의 "판단"만 확인해요.
 *
 * DB는 띄우지 않아요. Repository 자리에 가짜(@Mock)를 끼워 넣고
 * "이미 평점이 있다", "이 평점의 주인은 1번 회원이다" 같은 상황을 직접 만들어줘요.
 * MySQL이 꺼져 있어도 이 테스트는 돌아요.
 *
 * 대신 "URL이 /ratings가 맞는지", "토큰 없이 부르면 막히는지"는
 * 이 테스트가 절대 알려주지 않아요. 그건 RatingApiTest의 몫이에요.
 */
@ExtendWith(MockitoExtension.class) // @Mock이 붙은 가짜 객체를 만들어주는 확장이에요
class RatingServiceTest {

    private static final Long MY_MEMBER_ID = 1L;
    private static final Long OTHER_MEMBER_ID = 2L;
    private static final Long MOVIE_ID = 550L;
    private static final Long RATING_ID = 10L;

    @Mock
    private RatingRepository ratingRepository; // 진짜 DB 대신 들어가는 가짜 Repository

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private RatingService ratingService; // 위의 가짜 두 개를 주입받은 진짜 Service

    private Member me;

    @BeforeEach
    void setUp() {
        me = Member.builder()
                .email("challenger@umc.com")
                .password("암호화된비밀번호")
                .nickname("영화조아")
                .build();

        // memberId는 DB가 넣어주는 값(@GeneratedValue)이라 setter도, 빌더 인자도 없어요.
        // 단위 테스트에서는 DB가 없으니 리플렉션으로 직접 심어줘요.
        ReflectionTestUtils.setField(me, "memberId", MY_MEMBER_ID);
    }

    @Test
    @DisplayName("같은 영화에 평점을 중복 등록하면 409 RATING409_1을 던지고 저장하지 않는다")
    void createRatingWhenDuplicated() {
        // given: 회원은 존재하고, 이미 이 영화에 평점을 남겨 둔 상황
        given(memberRepository.findById(MY_MEMBER_ID)).willReturn(Optional.of(me));
        given(ratingRepository.existsByMember_MemberIdAndMovieId(MY_MEMBER_ID, MOVIE_ID))
                .willReturn(true);

        CreateRatingRequest request = new CreateRatingRequest(MOVIE_ID, 5, "좋았어요");

        // when: 평점을 등록하면
        ApiException exception = assertThrows(ApiException.class,
                () -> ratingService.create(MY_MEMBER_ID, request));

        // then: 409 RATING409_1 이 나오고, 저장은 시도조차 하지 않는다
        assertThat(exception.getStatus()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(exception.getCode()).isEqualTo("RATING409_1");
        assertThat(exception.getMessage()).isEqualTo("이미 이 영화에 평점을 남기셨습니다.");
        verify(ratingRepository, never()).save(any(Rating.class));
    }

    @Test
    @DisplayName("남의 평점을 수정하려 하면 403 RATING403_1을 던지고 저장하지 않는다")
    void updateRatingOfAnotherMember() {
        // given: 10번 평점의 주인은 1번 회원인 상황
        Rating ratingOfMine = Rating.builder()
                .member(me)
                .movieId(MOVIE_ID)
                .score(5)
                .comment("좋았어요")
                .build();
        given(ratingRepository.findById(RATING_ID)).willReturn(Optional.of(ratingOfMine));

        UpdateRatingRequest request = new UpdateRatingRequest(1, "별로예요");

        // when: 2번 회원이 그 평점을 수정하려 하면
        ApiException exception = assertThrows(ApiException.class,
                () -> ratingService.update(OTHER_MEMBER_ID, RATING_ID, request));

        // then: 403 RATING403_1 이 나오고, 원래 값도 그대로 남아 있다
        assertThat(exception.getStatus()).isEqualTo(HttpStatus.FORBIDDEN);
        assertThat(exception.getCode()).isEqualTo("RATING403_1");
        assertThat(exception.getMessage())
                .isEqualTo("본인이 작성한 평점만 수정하거나 삭제할 수 있습니다.");
        verify(ratingRepository, never()).save(any(Rating.class));
        assertThat(ratingOfMine.getScore()).isEqualTo(5);
        assertThat(ratingOfMine.getComment()).isEqualTo("좋았어요");
    }
}
