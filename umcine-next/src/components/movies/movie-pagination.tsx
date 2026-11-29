"use client";

import { useRouter } from "next/navigation";
import Pagination from "./pagination";

// 페이지 번호를 URL(?page=)로 바꿔서 서버 컴포넌트가 다시 데이터를 가져오게 해요.
export default function MoviePagination({
  page,
  totalPages,
}: {
  page: number;
  totalPages: number;
}) {
  const router = useRouter();
  return (
    <Pagination
      page={page}
      totalPages={totalPages}
      onPageChange={(nextPage) => router.push(`/?page=${nextPage}`)}
    />
  );
}
