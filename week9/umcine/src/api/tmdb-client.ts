import ky from "ky";
import { env } from "../config/env";

// base URL과 Authorization header를 한 번만 설정해 두고 모든 TMDB 요청이 공유해요.
// ky는 .json<T>()를 호출할 때 Accept header를 알아서 붙이고,
// 성공 범위가 아닌 HTTP status에서는 HTTPError를 던져요.
//
// ky는 전역 fetch를 쓰기 때문에 브라우저와 Node(서버 컴포넌트) 양쪽에서 그대로 동작해요.
// 그래서 영화 목록·상세는 Server Component에서 이 클라이언트를 바로 호출해요.
export const tmdbClient = ky.create({
  prefixUrl: `${env.tmdbApiBaseUrl}/`,
  hooks: {
    beforeRequest: [
      (request) => {
        // 토큰 확인을 모듈 최상단이 아니라 "요청하는 순간"으로 미뤘어요.
        // 최상단에서 throw하면 환경 변수가 없을 때 next build 자체가 실패해요.
        if (!env.tmdbAccessToken) {
          throw new Error(
            "NEXT_PUBLIC_TMDB_ACCESS_TOKEN이 필요해요. .env.local을 확인해 주세요.",
          );
        }
        request.headers.set("Authorization", `Bearer ${env.tmdbAccessToken}`);
      },
    ],
  },
});
