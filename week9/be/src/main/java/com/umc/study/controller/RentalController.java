package com.umc.study.controller;

import com.umc.study.service.RentalService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/rentals")
@RequiredArgsConstructor
@Tag(name = "대여 (3·4주차 실습)", description = "JdbcTemplate 연습용 대여 API. 영화 서비스와는 무관해요.")
public class RentalController {

    private final RentalService rentalService;

    // [미션 2] POST /rentals
    @Operation(summary = "대여 기록 생성 (토큰 불필요)", description = "3·4주차 실습 API예요. 응답은 공통 형식이 아니라 문자열입니다.")
    @PostMapping
    public String createRental(@RequestBody Map<String, Object> body) {
        rentalService.createRental(body);
        return "대여 기록이 생성되었습니다!";
    }

    // [선택] PATCH /rentals/1/return
    @Operation(summary = "반납 처리 (토큰 불필요)", description = "3·4주차 실습 API예요. 해당 대여 기록이 없으면 안내 문자열을 돌려줍니다.")
    @PatchMapping("/{rentalId}/return")
    public String returnBook(
            @Parameter(description = "반납할 대여 기록 ID", example = "1")
            @PathVariable Long rentalId) {
        int updated = rentalService.returnBook(rentalId);
        return updated > 0 ? "반납 처리가 완료되었습니다!" : "해당 대여 기록이 없습니다.";
    }
}
