import type { Metadata } from "next";

import { Header } from "../components/layout/header";
import Providers from "./providers";
import "../index.css";

export const metadata: Metadata = {
  title: "UMCine",
  description: "영화 정보를 확인하는 UMCine 서비스",
};

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="ko">
      <body>
        <Providers>
          <Header />
          {children}
        </Providers>
      </body>
    </html>
  );
}
