import { Suspense } from "react";
import type { Metadata } from "next";
import Footer from "../components/layout/footer";
import Header from "../components/layout/header";
import { HeaderSkeleton } from "../components/layout/header-skeleton";
import { Providers } from "./providers";
import "./globals.css";

/**
 * Vite → Next.js 마이그레이션 지점 ④
 *
 * index.html의 <html>·<head>·<body>와 __root.tsx의 Header/Outlet/Footer가
 * 이 파일 하나로 합쳐졌어요. <title>과 <meta>는 metadata 객체로 적어요.
 *
 * 이 파일은 Server Component예요. 안에서 쓰는 Providers만 Client Component라서,
 * 브라우저로 내려가는 JavaScript는 상호작용이 필요한 부분으로 제한돼요.
 */
export const metadata: Metadata = {
  // 각 페이지의 title이 "%s" 자리에 들어가요.
  title: {
    default: "UMCine",
    template: "%s | UMCine",
  },
  description: "TMDB 영화를 찾아보고 평점을 남기는 UMC 11기 실습 서비스예요.",
  openGraph: {
    title: "UMCine",
    description: "TMDB 영화를 찾아보고 평점을 남겨보세요.",
    type: "website",
  },
};

export default function RootLayout({
  children,
}: Readonly<{ children: React.ReactNode }>) {
  return (
    <html lang="ko">
      <body className="flex min-h-screen flex-col">
        <Providers>
          {/*
            Header는 usePathname()으로 "지금 어느 주소인지"를 읽어요.
            이 값은 요청을 받은 뒤에야 알 수 있어서, Cache Components 설정에서는
            Suspense 경계 안에 있어야 해요. 없으면 빌드가 이렇게 실패해요.
              Error: Next.js encountered URL data `usePathname()`
                     in a Client Component outside of `<Suspense>`.
            경계 밖(= 미리 만들어 두는 부분)은 같은 높이의 빈 헤더로 채워요.
          */}
          <Suspense fallback={<HeaderSkeleton />}>
            <Header />
          </Suspense>
          {children}
          <Footer />
        </Providers>
      </body>
    </html>
  );
}
