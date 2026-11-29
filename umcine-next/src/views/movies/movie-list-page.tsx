import MovieGrid from "../../components/movies/movie-grid";
import MoviePagination from "../../components/movies/movie-pagination";
import { getMovies } from "../../api/movies/get-movies";

// 서버 컴포넌트: 서버에서 TMDB를 호출해서 HTML로 내려줘요.
export async function MovieListPage({ page }: { page: number }) {
  let data;
  try {
    data = await getMovies({ page });
  } catch {
    return (
      <main className="mx-auto max-w-6xl px-6 py-10">
        <h1 className="mb-6 text-2xl font-bold">영화 목록</h1>
        <p>영화 목록을 불러오지 못했어요.</p>
      </main>
    );
  }

  return (
    <main className="mx-auto max-w-6xl px-6 py-10">
      <h1 className="mb-6 text-2xl font-bold">영화 목록</h1>
      {data.results.length === 0 ? (
        <p>조건에 맞는 영화가 없어요.</p>
      ) : (
        <>
          <MovieGrid movies={data.results} />
          <MoviePagination page={page} totalPages={data.total_pages} />
        </>
      )}
    </main>
  );
}
