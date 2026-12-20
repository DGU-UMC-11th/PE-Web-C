
package com.umc.movie.service;

import com.umc.movie.dto.CreateRatingRequest;
import com.umc.movie.dto.UpdateRatingRequest;
import com.umc.movie.entity.Member;
import com.umc.movie.entity.Rating;
import com.umc.movie.exception.ApiException;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import static org.springframework.test.util.ReflectionTestUtils.getField;

@ExtendWith(MockitoExtension.class)
class RatingServiceTest {

    @Mock
    private RatingRepository ratingRepository;

    @Mock
    private MemberRepository memberRepository;

    @InjectMocks
    private RatingService ratingService;

    @Test
    @DisplayName("중복 평점 등록 시 RATING409_1 예외가 발생한다")
    void createRatingWhenDuplicated() {

        // given
        Long memberId = 1L;
        Long movieId = 550L;

        Member member = mock(Member.class);
        CreateRatingRequest request = mock(CreateRatingRequest.class);

        when(request.movieId()).thenReturn(movieId);

        lenient().when(memberRepository.findById(memberId))
                .thenReturn(Optional.of(member));

        lenient().when(
                ratingRepository.existsByMember_MemberIdAndMovieId(
                        memberId,
                        movieId
                )
        ).thenReturn(true);

        // when
        ApiException exception = assertThrows(
                ApiException.class,
                () -> ratingService.createRating(memberId, request)
        );

        // then
        assertEquals(
                "RATING409_1",
                getField(exception, "code")
        );

        assertTrue(
                exception.getMessage().contains("이미")
        );

        verify(ratingRepository, never())
                .save(any(Rating.class));
    }

    @Test
    @DisplayName("다른 회원의 평점 수정 시 RATING403_1 예외가 발생한다")
    void updateRatingByOtherMember() {

        // given
        Long loginMemberId = 1L;
        Long ratingId = 7L;

        Member otherMember = mock(Member.class);
        Rating rating = mock(Rating.class);
        UpdateRatingRequest request = mock(UpdateRatingRequest.class);

        lenient().when(otherMember.getMemberId())
                .thenReturn(2L);

        lenient().when(rating.getMember())
                .thenReturn(otherMember);

        lenient().when(ratingRepository.findById(ratingId))
                .thenReturn(Optional.of(rating));

        // when
        ApiException exception = assertThrows(
                ApiException.class,
                () -> ratingService.updateRating(
                        loginMemberId,
                        ratingId,
                        request
                )
        );

        // then
        assertEquals(
                "RATING403_1",
                getField(exception, "code")
        );

        assertTrue(
                exception.getMessage().contains("권한")
                        || exception.getMessage().contains("본인")
                        || exception.getMessage().contains("다른")
        );

        verify(ratingRepository, never())
                .save(any(Rating.class));
    }
}
