"use client";

import { useQuery } from "@tanstack/react-query";
import Link from "next/link";
import { usePathname } from "next/navigation";
import { getMe } from "../../api/members/me";
import { useAuthStore } from "../../stores/auth-store";

const navLinkClass = "text-gray-500 hover:text-gray-900";
const activeNavLinkClass =
  "font-semibold text-gray-900 underline underline-offset-4";
const buttonClass =
  "rounded-md bg-blue-600 px-4 py-2 text-sm font-semibold text-white hover:bg-blue-700";

export function Header() {
  const pathname = usePathname();
  const linkClass = (href: string, exact = false) =>
    (exact ? pathname === href : pathname.startsWith(href))
      ? activeNavLinkClass
      : navLinkClass;
  const accessToken = useAuthStore((state) => state.accessToken);
  const meQuery = useQuery({
    queryKey: ["members", "me"],
    queryFn: getMe,
    enabled: Boolean(accessToken),
    staleTime: 5 * 60 * 1000,
    retry: false,
  });

  return (
    <header className="border-b border-gray-200 bg-white">
      <div className="mx-auto flex h-16 max-w-6xl items-center justify-between px-6">
        <div className="flex items-center gap-8">
          <Link href="/" className="flex items-center gap-2 text-lg font-bold">
            UMCine
          </Link>
          <nav className="flex items-center gap-6 text-sm">
            <Link href="/" className={linkClass("/", true)}>
              영화
            </Link>
            <Link href="/search" className={linkClass("/search")}>
              검색
            </Link>
            <Link href="/my" className={linkClass("/my")}>
              내 정보
            </Link>
          </nav>
        </div>

        <div className="flex items-center gap-2">
          <Link
            href="/search"
            aria-label="검색"
            className="flex size-9 items-center justify-center rounded-md border border-gray-200 text-gray-600 hover:bg-gray-100"
          >
            <svg
              viewBox="0 0 24 24"
              className="size-4"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
            >
              <circle cx="11" cy="11" r="7" />
              <path d="m20 20-3.5-3.5" />
            </svg>
          </Link>
          {!accessToken ? (
            <Link href="/login" className={buttonClass}>
              로그인
            </Link>
          ) : meQuery.isLoading ? (
            <span className="h-9 w-24 animate-pulse rounded-md bg-gray-200" />
          ) : (
            <Link href="/my" className={buttonClass}>
              마이페이지
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
