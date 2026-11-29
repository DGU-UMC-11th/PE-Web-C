import { Suspense } from "react";
import type { Metadata } from "next";
import { SearchScreen } from "../../screens/movies/search-screen";

export const metadata: Metadata = {
  title: "영화 검색",
  description: "보고 싶은 영화를 제목으로 찾아보세요.",
};

// metadata는 Server Component에서만 export할 수 있어요.
// 그래서 page.tsx는 서버로 두고, 상호작용이 있는 화면만 Client Component로 불러와요.
// useSearchParams()를 쓰는 컴포넌트라 Suspense 경계가 필요해요.
export default function SearchPage() {
  return (
    <Suspense
      fallback={
        <main className="flex flex-1 items-center justify-center py-24 text-muted">
          검색 화면을 준비하는 중이에요.
        </main>
      }
    >
      <SearchScreen />
    </Suspense>
  );
}
