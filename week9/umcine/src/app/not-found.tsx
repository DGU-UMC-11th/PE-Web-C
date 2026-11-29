import Link from "next/link";

// TanStack Router의 notFoundComponent가 Next.js에서는 이 파일이에요.
export default function NotFound() {
  return (
    <main className="flex flex-1 flex-col items-center justify-center gap-4 px-4 py-24 text-center">
      <p className="text-muted">페이지를 찾을 수 없어요.</p>
      <Link href="/" className="text-sm font-bold text-accent">
        영화 목록으로 돌아가기
      </Link>
    </main>
  );
}
