/**
 * Vite → Next.js 마이그레이션 지점 ①
 *
 * Vite는 `import.meta.env.VITE_*`, Next.js는 `process.env.NEXT_PUBLIC_*`를 써요.
 * 접두사가 다르면 값이 아예 들어오지 않으니 .env.local의 키 이름도 함께 바꿔야 해요.
 *
 * 또 기존 코드는 값이 없으면 모듈을 읽는 순간 throw했는데,
 * Next.js는 빌드할 때도 이 모듈을 읽어서(서버에서 실행) 환경 변수가 없으면 빌드가 깨져요.
 * 그래서 던지지 않고, 실제로 TMDB를 부르는 시점에 확인해요. (tmdb-client.ts)
 */
const TMDB_DEFAULT_BASE_URL = "https://api.themoviedb.org/3";

export const env = {
  tmdbApiBaseUrl: process.env.NEXT_PUBLIC_TMDB_API_BASE_URL || TMDB_DEFAULT_BASE_URL,
  tmdbAccessToken: process.env.NEXT_PUBLIC_TMDB_ACCESS_TOKEN || "",
  // 우리 서버(Spring)의 주소예요. 없으면 상대 경로로 요청해요.
  apiBaseUrl: process.env.NEXT_PUBLIC_API_BASE_URL || "",
};
