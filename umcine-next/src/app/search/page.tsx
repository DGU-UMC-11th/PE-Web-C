import type { Metadata } from "next";
import { Suspense } from "react";
import { SearchPage } from "../../views/movies/search-page";

export const metadata: Metadata = { title: "검색" };

export default function Page() {
  // useSearchParams를 쓰는 클라이언트 컴포넌트는 Suspense로 감싸야 해요.
  return (
    <Suspense fallback={null}>
      <SearchPage />
    </Suspense>
  );
}
