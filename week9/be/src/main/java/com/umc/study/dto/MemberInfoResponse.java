package com.umc.study.dto;

import com.umc.study.domain.Member;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.LocalDateTime;

public record MemberInfoResponse(
        @Schema(description = "회원 ID. 공개 API인 GET /members/{memberId}/ratings 를 부를 때 씁니다.", example = "1")
        Long memberId,

        @Schema(description = "이메일 (이 API로는 바꿀 수 없어요)", example = "challenger@umc.com")
        String email,

        @Schema(description = "닉네임", example = "영화조아")
        String nickname,

        @Schema(description = "가입 시각", example = "2026-11-29T21:00:00")
        LocalDateTime createdAt
) {
    // 엔티티를 그대로 응답하면 password까지 나가므로 반드시 DTO로 옮겨 담아요.
    // memberId는 프론트가 공개 API인 GET /members/{memberId}/ratings 를 부를 때 필요해서 함께 내려줘요.
    public static MemberInfoResponse from(Member member) {
        return new MemberInfoResponse(
                member.getMemberId(),
                member.getEmail(),
                member.getNickname(),
                member.getCreatedAt()
        );
    }
}
