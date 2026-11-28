import { MovieListPage } from "../features/movies/movie-list-page";
import { parsePageSearchParam } from "../utils/page-search-param";

export default async function Home({ searchParams }: PageProps<"/">) {
  const { page } = await searchParams;
  return <MovieListPage page={parsePageSearchParam(page)} />;
}
