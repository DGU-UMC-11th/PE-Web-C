import { Suspense } from "react";
import type { Metadata } from "next";
import { getMovies } from "../api/movies/get-movies";
import { ErrorState, EmptyState } from "../components/common/async-state";
import MovieGrid from "../components/movies/movie-grid";
import { MovieGridSkeleton } from "../components/movies/movie-grid-skeleton";
import Pagination from "../components/movies/pagination";

// TMDB는 500페이지까지 조회할 수 있지만, 화면에는 페이지 버튼을 5개만 보여줘요.
const VISIBLE_PAGES = 5;

export const metadata: Metadata = {
  title: "영화 목록",
  description: "지금 인기 있는 영화를 모아 봤어요.",
};

/**
 * Vite → Next.js 마이그레이션 지점 ⑥
 *
 * 기존: Client Component에서 useQuery로 TMDB를 불러 로딩 → 성공 순서로 그렸어요.
 *       (브라우저가 JS를 받고 실행한 뒤에야 영화 목록이 보여요)
 * 지금: Server Component가 서버에서 미리 불러 HTML을 만들어 보내요.
 *       즐겨찾기 버튼만 Client Component로 남아요.
 *
 * searchParams는 "요청을 받은 뒤에야" 알 수 있는 값이에요.
 * Next.js 16의 Cache Components 설정에서는 이런 값을 읽는 부분을
 * Suspense 경계 안에 둬야 해요. 그래서 헤더·제목은 미리 만들어 두고(정적),
 * 목록만 요청 때 채워요. → 빌드 결과에 ◐(부분 사전 렌더링)로 표시돼요.
 */
interface HomePageProps {
  searchParams: Promise<{ page?: string }>;
}

export default function HomePage({ searchParams }: HomePageProps) {
  return (
    <main className="mx-auto w-full max-w-[1440px] flex-1 px-4 pt-8 pb-16 sm:px-6 lg:px-20">
      <h1 className="mb-6 text-2xl font-bold tracking-tight">영화 목록</h1>

      <Suspense fallback={<MovieGridSkeleton />}>
        <MovieListSection searchParams={searchParams} />
      </Suspense>
    </main>
  );
}

async function MovieListSection({ searchParams }: HomePageProps) {
  const { page } = await searchParams;
  const parsedPage = Number(page);
  const currentPage =
    Number.isInteger(parsedPage) && parsedPage > 0 ? parsedPage : 1;

  // 서버에서 요청하므로 try/catch로 직접 오류를 다뤄요.
  // (useQuery의 isError 분기가 여기서는 catch가 돼요)
  //
  // try 블록 안에는 await만 두고 JSX는 밖에서 만들어요.
  // JSX를 try 안에서 만들면 "렌더링 중"에 생긴 오류는 이 catch로 잡히지 않아서
  // eslint의 react-hooks/error-boundaries 규칙이 막아줘요.
  let data: Awaited<ReturnType<typeof getMovies>> | null = null;
  try {
    data = await getMovies({ page: currentPage });
  } catch {
    data = null;
  }

  if (!data) {
    return <ErrorState message="영화 목록을 불러오지 못했어요." />;
  }

  const movies = data.results;
  const totalPages = Math.min(data.total_pages, VISIBLE_PAGES);

  return (
    <>
      {movies.length === 0 ? (
        <EmptyState message="조건에 맞는 영화가 없어요." />
      ) : (
        <MovieGrid movies={movies} />
      )}
      <Pagination currentPage={currentPage} totalPages={totalPages} />
    </>
  );
}
