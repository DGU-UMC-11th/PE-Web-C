import Link from "next/link";
import { cn } from "../../utils/cn";

interface PaginationProps {
  currentPage: number;
  totalPages: number;
}

/**
 * 기존에는 onChangePage를 받아 useNavigate로 이동했어요.
 * Next.js에서는 각 페이지를 그냥 링크로 만들었어요.
 *   - 버튼 → 링크가 되면서 이 컴포넌트가 Server Component가 돼요. (JS 0줄)
 *   - 주소가 눈에 보이니 새 탭으로 열기·북마크도 그대로 동작해요.
 *   - next/link가 이동할 때 알아서 맨 위로 스크롤해 줘서 window.scrollTo도 필요 없어요.
 */
function hrefForPage(page: number) {
  return page === 1 ? "/" : `/?page=${page}`;
}

export default function Pagination({
  currentPage,
  totalPages,
}: PaginationProps) {
  const pages = Array.from({ length: totalPages }, (_, index) => index + 1);
  const isFirst = currentPage <= 1;
  const isLast = currentPage >= totalPages;

  const arrowClassName =
    "grid size-9 place-items-center rounded-lg text-sm text-muted transition-colors hover:bg-surface-hover hover:text-ink";

  return (
    <nav
      className="mt-14 flex items-center justify-center gap-2"
      aria-label="페이지 이동"
    >
      {isFirst ? (
        <span
          className={cn(arrowClassName, "pointer-events-none opacity-30")}
          aria-hidden="true"
        >
          <span className="icon size-5 [--icon-url:url('/icons/chevron-left.svg')]" />
        </span>
      ) : (
        <Link
          href={hrefForPage(currentPage - 1)}
          aria-label="이전 페이지"
          className={arrowClassName}
        >
          <span
            className="icon size-5 [--icon-url:url('/icons/chevron-left.svg')]"
            aria-hidden="true"
          />
        </Link>
      )}

      <ol className="flex gap-1">
        {pages.map((page) => {
          const isActive = page === currentPage;

          return (
            <li key={page}>
              <Link
                href={hrefForPage(page)}
                aria-current={isActive ? "page" : undefined}
                className={cn(
                  "grid size-9 place-items-center rounded-lg text-sm text-muted transition-colors hover:bg-surface-hover hover:text-ink",
                  isActive &&
                    "bg-accent font-semibold text-white hover:bg-accent hover:text-white",
                )}
              >
                {page}
              </Link>
            </li>
          );
        })}
      </ol>

      {isLast ? (
        <span
          className={cn(arrowClassName, "pointer-events-none opacity-30")}
          aria-hidden="true"
        >
          <span className="icon size-5 [--icon-url:url('/icons/chevron-right.svg')]" />
        </span>
      ) : (
        <Link
          href={hrefForPage(currentPage + 1)}
          aria-label="다음 페이지"
          className={arrowClassName}
        >
          <span
            className="icon size-5 [--icon-url:url('/icons/chevron-right.svg')]"
            aria-hidden="true"
          />
        </Link>
      )}
    </nav>
  );
}
