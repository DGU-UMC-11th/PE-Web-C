import { MovieDetailPage } from "../../../features/movies/movie-detail-page";

export default async function Movie({ params }: PageProps<"/movies/[movieId]">) {
  const { movieId } = await params;
  return <MovieDetailPage key={movieId} movieId={movieId} />;
}
