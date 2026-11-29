import Link from "next/link";
import type { TmdbMovieListItem } from "../../api/movies/models";
import { formatReleaseDate } from "../../utils/movies/format-movie";
import { getTmdbPosterUrl } from "../../utils/movies/tmdb-image";
import { FavoriteButton } from "./favorite-button";
import { MoviePoster } from "./movie-poster";

interface MovieCardProps {
  movie: TmdbMovieListItem;
}

/**
 * Server Component예요. 제목·개봉일·포스터는 서버에서 HTML로 만들어 보내고,
 * 클릭이 필요한 즐겨찾기 버튼만 Client Component로 끼워 넣어요.
 *
 * TanStack Router: <Link to="/movies/$movieId" params={{ movieId }} />
 * Next.js:         <Link href={`/movies/${id}`} />
 */
export default function MovieCard({ movie }: MovieCardProps) {
  const { id, title, release_date, poster_path } = movie;
  const posterUrl = getTmdbPosterUrl(poster_path);

  return (
    <article className="flex flex-col gap-2.5">
      <div className="relative">
        <Link href={`/movies/${id}`}>
          <MoviePoster
            src={posterUrl}
            alt={`${title} 포스터`}
            className="aspect-[2/3] w-full rounded-xl bg-surface-hover"
          />
        </Link>

        <FavoriteButton
          movieId={id}
          movieTitle={title}
          className="absolute top-2.5 right-2.5"
        />
      </div>

      <div className="flex min-w-0 flex-col gap-0.5">
        <Link href={`/movies/${id}`}>
          <h2
            className="overflow-hidden text-[15px] leading-[1.4] font-semibold whitespace-nowrap text-ellipsis"
            title={title}
          >
            {title}
          </h2>
        </Link>
        <p className="text-[13px] text-muted">
          {formatReleaseDate(release_date)}
        </p>
      </div>
    </article>
  );
}
