import { NextResponse } from "next/server";

export async function GET(
    request: Request,
    context: { params: Promise<{ path: string[] }> },
) {
    const token = process.env.TMDB_ACCESS_TOKEN;
    const baseUrl = process.env.NEXT_PUBLIC_TMDB_API_BASE_URL;

    if (!token || !baseUrl) {
        return NextResponse.json(
            { error: "TMDB 환경 변수가 설정되지 않았습니다." },
            { status: 500 },
        );
    }

    const { path } = await context.params;

    const allowed =
        (path.length === 2 &&
            path[0] === "movie" &&
            path[1] === "popular") ||
        (path.length === 2 &&
            path[0] === "search" &&
            path[1] === "movie") ||
        (path.length === 2 &&
            path[0] === "movie" &&
            /^\d+$/.test(path[1]));

    if (!allowed) {
        return NextResponse.json(
            { error: "허용되지 않은 요청입니다." },
            { status: 404 },
        );
    }

    const incomingUrl = new URL(request.url);
    const tmdbUrl = new URL(
        path.join("/"),
        `${baseUrl.replace(/\/$/, "")}/`,
    );

    tmdbUrl.search = incomingUrl.search;

    try {
        const response = await fetch(tmdbUrl, {
            headers: {
                Authorization: `Bearer ${token}`,
                Accept: "application/json",
            },
            cache: "no-store",
        });

        return new Response(await response.text(), {
            status: response.status,
            headers: {
                "Content-Type": "application/json",
                "Cache-Control": "no-store",
            },
        });
    } catch {
        return NextResponse.json(
            { error: "TMDB 요청에 실패했습니다." },
            { status: 502 },
        );
    }
}
