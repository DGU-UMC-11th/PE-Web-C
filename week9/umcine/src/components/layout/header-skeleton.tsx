// Header가 준비되기 전에 보여줄 같은 높이의 빈 헤더예요.
// 상호작용이 없으니 Server Component이고, 미리 만들어 둘 수 있어요.
export function HeaderSkeleton() {
  return (
    <header className="sticky top-0 z-10 border-b border-border bg-surface">
      <div className="mx-auto flex max-w-[1440px] items-center justify-between gap-4 px-4 py-4 sm:px-6 lg:px-20 lg:py-6">
        <div className="flex items-center gap-2.5">
          <span className="flex size-8 items-center justify-center rounded-lg border-2 border-ink">
            <span
              className="icon size-6 text-ink [--icon-url:url('/icons/movie.svg')]"
              aria-hidden="true"
            />
          </span>
          <span className="text-xl font-black tracking-[-0.7px] text-ink">
            UMCine
          </span>
        </div>
        <span
          className="h-[42px] w-28 animate-pulse rounded-lg bg-surface-hover"
          aria-hidden="true"
        />
      </div>
    </header>
  );
}
