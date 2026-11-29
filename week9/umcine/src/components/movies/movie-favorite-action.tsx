"use client";

import { useFavoriteStatusQuery } from "../../hooks/use-favorites";
import { FavoriteButton } from "./favorite-button";

interface MovieFavoriteActionProps {
  movieId: number;
  movieTitle: string;
}

/**
 * 상세 화면의 즐겨찾기 버튼이에요.
 * "이 영화 하나만" 확인하는 단건 조회(GET /favorites/{movieId})는 토큰이 필요해서
 * 서버 컴포넌트에서 부를 수 없어요. (토큰은 브라우저 localStorage에 있어요)
 * 그래서 이 조각만 Client Component로 떼어냈어요.
 */
export function MovieFavoriteAction({
  movieId,
  movieTitle,
}: MovieFavoriteActionProps) {
  const favoriteStatusQuery = useFavoriteStatusQuery(movieId);

  return (
    <FavoriteButton
      movieId={movieId}
      movieTitle={movieTitle}
      variant="label"
      isFavorite={favoriteStatusQuery.data}
    />
  );
}
