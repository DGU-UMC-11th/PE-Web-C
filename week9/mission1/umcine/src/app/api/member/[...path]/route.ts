import type { NextRequest } from "next/server";

const memberResources = new Set(["auth", "members", "favorites", "ratings"]);

async function forwardMemberRequest(request: NextRequest, context: RouteContext<"/api/member/[...path]">) {
  const { path } = await context.params;
  if (!memberResources.has(path[0]) || path.some((part) => part === "." || part === ".." || /[\\/]/.test(part))) {
    return Response.json({ message: "회원 API 경로를 찾을 수 없어요." }, { status: 404 });
  }

  const headers = new Headers();
  // The browser calls Next.js on its own origin. The backend receives a server-to-server request.
  for (const name of ["authorization", "content-type", "accept"]) {
    const value = request.headers.get(name);
    if (value) headers.set(name, value);
  }

  const baseUrl = process.env.MEMBER_API_BASE_URL || "http://localhost:8080";
  try {
    const url = new URL(path.map(encodeURIComponent).join("/"), `${baseUrl.replace(/\/+$/, "")}/`);
    url.search = request.nextUrl.search;
    const response = await fetch(url, {
      method: request.method,
      headers,
      body: request.body ? await request.arrayBuffer() : undefined,
      cache: "no-store",
      redirect: "error",
      signal: AbortSignal.any([request.signal, AbortSignal.timeout(9000)]),
    });

    const responseHeaders = new Headers({ "Cache-Control": "no-store" });
    const contentType = response.headers.get("content-type");
    if (contentType) responseHeaders.set("content-type", contentType);
    return new Response(response.body, { status: response.status, headers: responseHeaders });
  } catch {
    return Response.json({ message: "회원 서버에 연결할 수 없어요." }, { status: 502 });
  }
}

export {
  forwardMemberRequest as GET,
  forwardMemberRequest as POST,
  forwardMemberRequest as PATCH,
  forwardMemberRequest as DELETE,
};
