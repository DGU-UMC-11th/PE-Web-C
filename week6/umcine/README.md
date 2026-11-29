# UMCine — 6주차 (TanStack Query)

5주차의 `useEffect` + `useState` 요청을 **TanStack Query**로 옮기고, 캐시로 불필요한 네트워크 왕복을 줄인 버전이에요.

## 실행 전 준비

### 1. 패키지 설치

```bash
pnpm install
pnpm add @tanstack/react-query
pnpm add -D @tanstack/react-query-devtools
```

### 2. TMDB 토큰

```bash
cp .env.example .env.local
```

`.env.local`에 **API Read Access Token**(`eyJ...`)을 넣어요. 한글 자리표시자가 남아 있으면
HTTP 헤더에 한글을 넣을 수 없어 `Failed to construct 'Headers'` 오류가 납니다.

### 3. 실행

```bash
pnpm dev
```

## 바뀐 것

| | 5주차 | 6주차 |
|---|---|---|
| 요청 | `useEffect` 안에서 직접 호출 | `useQuery` |
| 상태 | `data` / `isLoading` / `error` state 3~4개 | query 객체 하나 |
| 경쟁 상태 | 정리 함수의 `ignore` 플래그로 직접 방어 | Query가 처리 |
| 다시 시도 | `retryCount` state를 의존성에 추가 | `refetch()` |
| 캐시 | 없음 (매번 재요청) | `staleTime` 동안 재사용 |

## query key

```
["movies", "list",   { page }]
["movies", "search", { query }]
["movies", "detail", movieId]
```

세 화면이 같은 key를 쓰면 서로의 캐시를 덮어써요. 그래서 **query function의 결과에 영향을 주는 값
(페이지 번호 · 검색어 · 영화 ID)을 key에 포함**해요.

## 캐시 설정

- 전역 기본값: `staleTime: 60 * 1000` (`src/main.tsx`)
- 상세만 따로: `staleTime: 30 * 1000` (`src/api/movies/queries.ts`)

목록에서 1 → 2 → 1페이지로 이동하면, 1분이 지나지 않은 동안에는 Network 탭에 새 요청이 찍히지 않아요.

- **staleTime**: 데이터를 최신으로 취급하는 시간. 지나면 `stale`이 되지만 캐시가 지워지진 않아요.
- **gcTime**: query를 쓰는 컴포넌트가 사라진 뒤 캐시를 메모리에서 지우기까지의 시간 (기본 5분).

## isPending과 isLoading

- 목록 · 상세 → `isPending` (첫 데이터가 준비되길 기다림)
- 검색 → `isLoading` (`enabled`로 조건부 요청이라, 실제로 요청 중일 때만 로딩 표시)

검색어가 없으면 `enabled: false`라 요청하지 않는데도 `isPending`은 참이에요. 그래서 검색 화면은
`isLoading`을 쓰고, 상세 화면은 잘못된 영화 번호 안내를 로딩보다 **먼저** 처리해요.

## 선택 미션 — queryOptions

`src/api/movies/queries.ts`에서 `queryOptions`로 query key와 query function을 묶었어요.
화면에서는 이렇게만 써요.

```ts
const moviesQuery = useQuery(movieQueries.list(currentPage));
const searchQuery = useQuery(movieQueries.search(normalizedQuery));
const movieDetailQuery = useQuery(movieQueries.detail(parsedMovieId));
```

key 구조를 바꿔야 할 때 화면 코드를 건드리지 않아도 되고, key와 함수가 어긋날 일도 없어요.
