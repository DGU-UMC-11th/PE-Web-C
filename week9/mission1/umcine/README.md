# UMCine · Next.js

영화 목록, 검색, 상세 보기와 회원가입, 로그인, 내 정보, 즐겨찾기, 평점 기능을 제공하는 영화 앱입니다.

## 실행

Node.js 22.12 이상과 pnpm을 설치한 뒤, 이 폴더에서 실행합니다.

```bash
pnpm install
pnpm dev
```

브라우저에서 `http://localhost:3000`을 엽니다.

## 환경 변수

프로젝트 루트에 `.env.example`을 복사해 `.env.local`을 만들고, `TMDB_ACCESS_TOKEN`에 TMDB API 읽기 액세스 토큰을 입력합니다.

```dotenv
TMDB_API_BASE_URL=https://api.themoviedb.org/3
TMDB_ACCESS_TOKEN=YOUR_TMDB_READ_ACCESS_TOKEN
MEMBER_API_BASE_URL=http://localhost:8080
```

영화 조회는 Next.js의 `/api/tmdb`를 거쳐 TMDB에 요청합니다. 회원가입, 로그인, 내 정보, 즐겨찾기, 평점을 사용하려면 기존 회원 서버를 실행합니다. Next.js의 `/api/member` 경로가 `MEMBER_API_BASE_URL`로 요청을 전달합니다.

## 주요 경로

- `/`: 영화 목록
- `/search`: 영화 검색
- `/signup`: 회원가입
- `/login`: 로그인
- `/movies/[movieId]`: 영화 상세, 즐겨찾기, 내 평점
- `/mypage`: 내 정보 및 즐겨찾기 조회
- `/mypage/edit`: 닉네임 수정

## 필수 미션 변경 사항

- `src/app/`의 `page.tsx`와 `layout.tsx`로 기존 URL과 공통 레이아웃을 옮겼습니다. 페이지 이동은 `next/link`, `useRouter`, `usePathname`을 사용합니다.
- 영화 목록과 검색은 Server Component에서 `searchParams`를 읽고, 영화 상세는 `params`에서 영화 ID를 읽습니다. React Query, 폼, 버튼은 Client Component에서 처리합니다.
- `src/app/providers.tsx`에서 브라우저가 화면을 준비한 뒤 Zustand 로그인 상태를 복원합니다. `src/components/auth/auth-gate.tsx`는 복원이 끝난 뒤 `/login`과 `/mypage` 접근을 처리합니다.
- `src/app/api/tmdb/[...path]/route.ts`에서 서버 환경 변수로 TMDB를 호출합니다. 회원 API는 `src/app/api/member/[...path]/route.ts`에서 기존 Spring 서버로 전달합니다. Tailwind CSS는 `postcss.config.mjs`에서 불러옵니다.

프로덕션 빌드와 린트는 `pnpm build`, `pnpm lint`로 확인할 수 있습니다.
이 Windows 환경에서 Turbopack이 Tailwind CSS를 처리하는 중 종료되어, 실행과 빌드 스크립트에 webpack을 지정했습니다.

### 최종 확인 결과

- `pnpm build`, `pnpm lint` 통과.
- 실제 TMDB 응답으로 영화 2페이지 이동, 검색어를 포함한 URL, 영화 상세 표시를 브라우저에서 확인했습니다.
- 기존 Spring 회원 서버를 임시 H2 데이터베이스에 연결해 회원가입, 중복 검사, 로그인, 닉네임 수정과 즐겨찾기·평점의 API 동작을 확인했습니다. 브라우저에서도 로그인 상태 유지, 로그아웃, 비로그인 접근 제한, 즐겨찾기 추가, 평점 저장을 확인했습니다.

### 트러블슈팅

브라우저의 회원 요청을 Next.js의 `rewrites`로 넘겼을 때 Spring 서버가 `403 Invalid CORS request`를 반환했습니다. 기존 서버의 허용 주소는 `http://localhost:5173`이었고, 요청의 `Origin`에는 새 Next.js 주소가 남아 있었습니다. `/api/member/[...path]` Route Handler에서 인증과 본문에 필요한 헤더로 서버 간 요청을 만들도록 바꾼 뒤 회원 기능을 다시 검증했습니다.
