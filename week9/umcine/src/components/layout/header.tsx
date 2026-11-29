"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";
import { useMeQuery } from "../../hooks/use-me-query";
import { useAuthStore } from "../../stores/auth-store";
import { cn } from "../../utils/cn";

/**
 * TanStack Router → Next.js
 *   Link to=""            → next/link의 href
 *   useLocation().pathname → usePathname()
 *
 * 토큰(localStorage)에 따라 보이는 내용이 달라지므로 Client Component예요.
 * 복원이 끝나기 전에는 로그인/마이페이지 버튼을 그리지 않고 자리만 잡아요.
 * 서버가 그린 HTML과 브라우저가 그린 결과가 달라지는 걸 막으려는 거예요.
 */
const NAV_ITEMS = [
  { label: "영화", href: "/" },
  { label: "검색", href: "/search" },
] as const;

export default function Header() {
  const pathname = usePathname();
  const accessToken = useAuthStore((state) => state.accessToken);
  const hasHydrated = useAuthStore((state) => state.hasHydrated);
  const meQuery = useMeQuery();

  return (
    <header className="sticky top-0 z-10 border-b border-border bg-surface">
      <div className="mx-auto flex max-w-[1440px] items-center justify-between gap-4 px-4 py-4 sm:px-6 lg:px-20 lg:py-6">
        <div className="flex items-center gap-6 lg:gap-[42px]">
          <Link href="/" className="flex items-center gap-2.5">
            <span className="flex size-8 items-center justify-center rounded-lg border-2 border-ink">
              <span
                className="icon size-6 text-ink [--icon-url:url('/icons/movie.svg')]"
                aria-hidden="true"
              />
            </span>
            <span className="text-xl font-black tracking-[-0.7px] text-ink">
              UMCine
            </span>
          </Link>

          <nav aria-label="주요 메뉴">
            <ul className="flex items-center gap-5 lg:gap-[30px]">
              {NAV_ITEMS.map(({ label, href }) => {
                const isActive = pathname === href;

                return (
                  <li key={href}>
                    <Link
                      href={href}
                      aria-current={isActive ? "page" : undefined}
                      className={cn(
                        "text-sm font-bold text-secondary",
                        isActive && "text-ink underline",
                      )}
                    >
                      {label}
                    </Link>
                  </li>
                );
              })}
            </ul>
          </nav>
        </div>

        <div className="flex items-center gap-2.5">
          <Link
            href="/search"
            aria-label="검색"
            className="flex size-[42px] items-center justify-center rounded-lg border border-border bg-surface"
          >
            <span
              className="icon size-6 text-ink [--icon-url:url('/icons/search.svg')]"
              aria-hidden="true"
            />
          </Link>

          {/* 토큰 복원 전 → 자리만, 토큰 없으면 → 로그인, 조회 중 → 자리만, 조회됨 → 마이페이지 */}
          {!hasHydrated ? (
            <span
              className="h-[42px] w-28 animate-pulse rounded-lg bg-surface-hover"
              aria-hidden="true"
            />
          ) : !accessToken ? (
            <>
              <Link
                href="/signup"
                className="hidden h-[42px] items-center justify-center rounded-lg border border-border bg-surface px-4 text-sm font-extrabold text-ink sm:flex"
              >
                회원가입
              </Link>
              <Link
                href="/login"
                className="flex h-[42px] items-center justify-center rounded-lg border border-white bg-accent px-4 text-sm font-extrabold text-white"
              >
                로그인
              </Link>
            </>
          ) : meQuery.isLoading ? (
            <span
              className="h-[42px] w-28 animate-pulse rounded-lg bg-surface-hover"
              aria-hidden="true"
            />
          ) : (
            <Link
              href="/me"
              className="flex h-[42px] items-center justify-center rounded-lg border border-border bg-surface px-4 text-sm font-extrabold text-ink"
            >
              {meQuery.data ? `${meQuery.data.nickname} 님` : "마이페이지"}
            </Link>
          )}
        </div>
      </div>
    </header>
  );
}
