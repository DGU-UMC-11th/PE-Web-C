import type { NextRequest } from "next/server";

export async function GET(request: NextRequest, context: RouteContext<"/api/tmdb/[...path]">) {
  const path = (await context.params).path.join("/");
  const isSearch = path === "search/movie";
  const isList = isSearch || path === "movie/popular";
  if (!isList && !/^movie\/[1-9]\d*$/.test(path)) {
    return Response.json({ message: "영화 API 경로를 찾을 수 없어요." }, { status: 404 });
  }

  const token = process.env.TMDB_ACCESS_TOKEN;
  if (!token) {
    return Response.json({ message: "TMDB 환경 변수가 필요해요." }, { status: 503 });
  }

  const baseUrl = process.env.TMDB_API_BASE_URL || "https://api.themoviedb.org/3";
  try {
    const url = new URL(path, `${baseUrl.replace(/\/+$/, "")}/`);
    url.searchParams.set("language", "ko-KR");
    if (isList) url.searchParams.set("page", request.nextUrl.searchParams.get("page") ?? "1");
    if (isSearch) {
      url.searchParams.set("query", request.nextUrl.searchParams.get("query") ?? "");
      url.searchParams.set("include_adult", "false");
    }

    const response = await fetch(url, {
      headers: { Authorization: `Bearer ${token}` },
      redirect: "error",
      signal: AbortSignal.any([request.signal, AbortSignal.timeout(8000)]),
    });
    if (!response.ok) {
      return Response.json({ message: "TMDB에서 영화를 불러오지 못했어요." }, { status: response.status });
    }
    return Response.json(await response.json());
  } catch {
    return Response.json({ message: "TMDB에 연결할 수 없어요." }, { status: 502 });
  }
}
