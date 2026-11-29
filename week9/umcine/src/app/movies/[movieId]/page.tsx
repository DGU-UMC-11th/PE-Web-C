import { Suspense } from "react";
import type { Metadata } from "next";
import Image from "next/image";
import Link from "next/link";
import { getMovieDetail } from "../../../api/movies/get-movie-detail";
import { ErrorState } from "../../../components/common/async-state";
import { MovieFavoriteAction } from "../../../components/movies/movie-favorite-action";
import { MoviePoster } from "../../../components/movies/movie-poster";
import { MyRatingPanel } from "../../../components/movies/my-rating-panel";
import {
  formatReleaseDate,
  formatRuntime,
} from "../../../utils/movies/format-movie";
import { getMovieDetailErrorMessage } from "../../../utils/movies/get-movie-detail-error-message";
import {
  getTmdbBackdropUrl,
  getTmdbPosterUrl,
} from "../../../utils/movies/tmdb-image";

/**
 * TanStack Router: routes/movies.$movieId.tsx + useParams({ from: "/movies/$movieId" })
 * Next.js:         app/movies/[movieId]/page.tsx + params prop
 *
 * params는 요청을 받은 뒤에 알 수 있는 값이라 Promise로 들어오고,
 * 읽는 부분은 Suspense 경계 안에 둬요.
 */
interface MovieDetailPageProps {
  params: Promise<{ movieId: string }>;
}

function parseMovieId(movieId: string) {
  const parsed = Number(movieId);
  return Number.isInteger(parsed) && parsed > 0 ? parsed : null;
}

// 영화마다 탭 제목과 공유 미리보기가 달라지도록 generateMetadata를 써요.
// 이 기능은 Server Component에서만 export할 수 있어요.
export async function generateMetadata({
  params,
}: MovieDetailPageProps): Promise<Metadata> {
  const { movieId } = await params;
  const parsedMovieId = parseMovieId(movieId);

  if (!parsedMovieId) {
    return { title: "영화를 찾을 수 없어요" };
  }

  try {
    const movie = await getMovieDetail(parsedMovieId);
    const backdropUrl = getTmdbBackdropUrl(movie.backdrop_path);

    return {
      title: movie.title,
      description: movie.overview || `${movie.title} 상세 정보예요.`,
      openGraph: {
        title: `${movie.title} | UMCine`,
        description: movie.overview || `${movie.title} 상세 정보예요.`,
        images: backdropUrl ? [backdropUrl] : undefined,
      },
    };
  } catch {
    // 메타데이터 때문에 화면 전체가 실패하면 안 되니 기본값으로 넘어가요.
    return { title: "영화 상세" };
  }
}

export default function MovieDetailPage({ params }: MovieDetailPageProps) {
  return (
    <Suspense
      fallback={
        <main
          className="mx-auto flex max-w-[1440px] flex-1 items-center justify-center bg-page px-4 py-24 text-center text-muted sm:px-6 lg:px-20"
          aria-busy="true"
        >
          영화 정보를 불러오는 중이에요.
        </main>
      }
    >
      <MovieDetailSection params={params} />
    </Suspense>
  );
}

async function MovieDetailSection({ params }: MovieDetailPageProps) {
  const { movieId } = await params;
  const parsedMovieId = parseMovieId(movieId);

  if (!parsedMovieId) {
    return (
      <main className="mx-auto flex w-full max-w-[1440px] flex-1 flex-col items-center justify-center bg-page px-4 sm:px-6 lg:px-20">
        <ErrorState message="올바르지 않은 영화 번호예요." />
        <Link href="/" className="text-sm font-bold text-accent">
          영화 목록으로 돌아가기
        </Link>
      </main>
    );
  }

  // try 안에는 await만 두고 JSX는 밖에서 만들어요.
  // (JSX를 try 안에서 만들면 렌더링 중 오류가 이 catch로 잡히지 않아요)
  let movie: Awaited<ReturnType<typeof getMovieDetail>> | null = null;
  let loadError: unknown = null;
  try {
    movie = await getMovieDetail(parsedMovieId);
  } catch (error) {
    loadError = error;
  }

  if (!movie) {
    return (
      <main className="mx-auto flex w-full max-w-[1440px] flex-1 flex-col items-center justify-center bg-page px-4 sm:px-6 lg:px-20">
        {/* 404와 그 밖의 오류를 구분해 안내해요. */}
        <ErrorState message={getMovieDetailErrorMessage(loadError)} />
        <Link href="/" className="text-sm font-bold text-accent">
          영화 목록으로 돌아가기
        </Link>
      </main>
    );
  }

  const backdropUrl = getTmdbBackdropUrl(movie.backdrop_path);
  const posterUrl = getTmdbPosterUrl(movie.poster_path);
  const genreNames = movie.genres.map((genre) => genre.name).join(", ");

  return (
    <main className="flex flex-1 flex-col bg-page">
      <div className="relative h-[220px] w-full overflow-hidden sm:h-[300px] lg:h-[360px]">
        {backdropUrl ? (
          <Image
            src={backdropUrl}
            alt=""
            aria-hidden="true"
            fill
            sizes="100vw"
            // 첫 화면에 바로 보이는 큰 이미지라 지연 로딩을 끄고 먼저 받아요.
            priority
            className="object-cover"
          />
        ) : (
          <div className="grid h-full w-full place-items-center bg-ink/80 text-sm text-white/70">
            이미지 없음
          </div>
        )}

        <div className="absolute inset-0 flex flex-col justify-between bg-gradient-to-t from-ink/80 to-transparent px-4 py-4 sm:px-6 sm:py-6 lg:px-20">
          <Link
            href="/"
            className="flex items-center gap-1 self-start text-[13px] font-bold text-white"
          >
            <span
              className="icon size-6 text-white [--icon-url:url('/icons/chevron-left.svg')]"
              aria-hidden="true"
            />
            영화 목록
          </Link>

          <div className="flex w-full max-w-[800px] flex-col gap-2">
            <h1 className="text-2xl font-bold tracking-[-1.2px] text-white sm:text-[46px] sm:leading-[49.68px] sm:tracking-[-2.3px]">
              {movie.title}
            </h1>
            <p className="text-sm text-white">{movie.original_title}</p>
            <div className="flex flex-wrap items-center gap-2 text-[13px] font-bold text-white">
              <span>{formatReleaseDate(movie.release_date)}</span>
              {genreNames && <span>{genreNames}</span>}
              <span>{formatRuntime(movie.runtime)}</span>
            </div>
          </div>
        </div>
      </div>

      <div className="mx-auto flex w-full max-w-[1440px] flex-col gap-8 px-4 py-6 sm:px-6 lg:flex-row lg:px-20">
        <MoviePoster
          src={posterUrl}
          alt={`${movie.title} 포스터`}
          sizes="200px"
          className="h-[286px] w-[200px] shrink-0 self-center rounded-[10px] shadow-[0px_12px_30px_rgba(12,15,20,0.12)] lg:self-start"
        />

        <div className="flex flex-1 flex-col gap-3">
          {movie.tagline && (
            <h2 className="text-[21px] font-bold tracking-[-0.63px] text-ink">
              {movie.tagline}
            </h2>
          )}
          <p className="leading-6 text-secondary">
            {movie.overview || "줄거리 정보가 없어요."}
          </p>

          <div>
            <MovieFavoriteAction movieId={movie.id} movieTitle={movie.title} />
          </div>
        </div>

        <MyRatingPanel movieId={movie.id} />
      </div>
    </main>
  );
}
