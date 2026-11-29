package com.umc.study.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * ALB 타겟 그룹이 10초마다 찔러보는 health check 엔드포인트.
 *
 * 일부러 DB를 건드리지 않아요.
 * 여기서 DB를 조회하면 DB가 잠깐 느려질 때마다 멀쩡한 서버가
 * "비정상"으로 판정돼서 타겟 그룹에서 빠져버려요. (= 스스로 장애를 만드는 셈)
 * "이 프로세스가 요청을 받을 수 있는 상태인가"만 답하면 충분합니다.
 */
@RestController
@Tag(name = "상태 확인", description = "로드 밸런서가 서버 생존을 확인하는 API")
public class HealthController {

    @Operation(
            summary = "서버 생존 확인 (토큰 불필요)",
            description = """
                    `{"status":"UP"}` 을 돌려줍니다. DB를 조회하지 않습니다.
                    DB가 잠깐 느릴 때마다 멀쩡한 서버가 '비정상'으로 빠지면 안 되기 때문입니다.
                    """
    )
    @GetMapping("/health")
    public ResponseEntity<Map<String, String>> health() {
        return ResponseEntity.ok(Map.of("status", "UP"));
    }
}
