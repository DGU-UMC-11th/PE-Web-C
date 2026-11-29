export default function Footer() {
  return (
    <footer className="border-t border-border bg-surface">
      <div className="mx-auto flex max-w-[1440px] flex-col items-center justify-center gap-2 px-4 py-4 text-center text-xs text-secondary sm:flex-row sm:justify-end sm:px-6 sm:text-left lg:px-20">
        {/* SVG는 next/image가 최적화하지 않아요. public에서 그대로 내려주면 되므로 img를 써요. */}
        {/* eslint-disable-next-line @next/next/no-img-element */}
        <img
          src="/images/logos/tmdb-mark.svg"
          alt=""
          aria-hidden="true"
          width={24}
          height={24}
          className="size-6"
        />
        <p>
          This product uses the TMDB API but is not endorsed or certified by{" "}
          <a
            href="https://www.themoviedb.org/?language=ko"
            target="_blank"
            rel="noreferrer"
            className="underline"
          >
            TMDB
          </a>
          .
        </p>
      </div>
    </footer>
  );
}
