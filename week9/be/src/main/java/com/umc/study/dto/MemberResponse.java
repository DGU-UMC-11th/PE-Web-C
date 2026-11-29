package com.umc.study.dto;

import com.umc.study.domain.Member;
import io.swagger.v3.oas.annotations.media.Schema;

// 엔티티를 그대로 돌려주면 password까지 나가므로 필요한 값만 옮겨 담아요.
public record MemberResponse(
        @Schema(description = "회원 ID", example = "1")
        Long memberId,

        @Schema(description = "이메일", example = "challenger@umc.com")
        String email,

        @Schema(description = "닉네임", example = "영화조아")
        String nickname
) {
    public static MemberResponse from(Member member) {
        return new MemberResponse(member.getMemberId(), member.getEmail(), member.getNickname());
    }
}
