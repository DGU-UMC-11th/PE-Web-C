package com.umc.movie.service;

import com.umc.movie.dto.CreateMovieRecordRequest;
import com.umc.movie.entity.Favorite;
import com.umc.movie.entity.Member;
import com.umc.movie.repository.FavoriteRepository;
import com.umc.movie.repository.MemberRepository;
import com.umc.movie.repository.RatingRepository;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@SpringBootTest
class MovieRecordRollbackTest {

    @Autowired
    private MovieRecordService movieRecordService;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private RatingRepository ratingRepository;

    // 즐겨찾기 저장 단계에서 오류를 발생시키기 위한 Mock
    @MockitoBean
    private FavoriteRepository favoriteRepository;

    @Test
    @DisplayName("즐겨찾기 저장 실패 시 앞서 저장한 평점도 롤백된다")
    void rollbackWhenFavoriteSaveFails() {

        // given: 테스트용 회원 생성
        Member member = memberRepository.save(
                Member.builder()
                        .email("rollback-test@umc.com")
                        .password("$2a$10$abcdefghijklmnopqrstuv")
                        .nickname("롤백테스터")
                        .build()
        );

        Long memberId = member.getMemberId();
        Long movieId = 999001L;

        CreateMovieRecordRequest request =
                new CreateMovieRecordRequest(
                        movieId,
                        5,
                        "트랜잭션 롤백 테스트",
                        true
                );

        // 처음에는 평점이 없어야 함
        assertFalse(
                ratingRepository.existsByMember_MemberIdAndMovieId(
                        memberId,
                        movieId
                )
        );

        // 즐겨찾기는 아직 등록되지 않은 것으로 설정
        when(
                favoriteRepository.existsByMember_MemberIdAndMovieId(
                        memberId,
                        movieId
                )
        ).thenReturn(false);

        // 두 번째 저장 단계에서 강제로 오류 발생
        when(
                favoriteRepository.save(any(Favorite.class))
        ).thenThrow(
                new IllegalStateException("즐겨찾기 저장 강제 실패")
        );

        // when: 평점 저장 후 즐겨찾기 저장에서 예외 발생
        assertThrows(
                IllegalStateException.class,
                () -> movieRecordService.create(memberId, request)
        );

        // then: 앞서 저장한 평점도 롤백되어야 함
        assertFalse(
                ratingRepository.existsByMember_MemberIdAndMovieId(
                        memberId,
                        movieId
                ),
                "즐겨찾기 저장 실패 시 평점도 롤백되어야 합니다."
        );
    }
}
