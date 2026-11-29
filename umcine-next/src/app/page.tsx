import { MovieListPage } from "../views/movies/movie-list-page";

export default async function HomePage({
  searchParams,
}: {
  searchParams: Promise<{ page?: string }>;
}) {
  const { page } = await searchParams;
  const parsed = Number(page);
  const currentPage = Number.isInteger(parsed) && parsed > 0 ? parsed : 1;

  return <MovieListPage page={currentPage} />;
}
