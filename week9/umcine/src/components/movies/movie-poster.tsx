import Image from "next/image";
import { cn } from "../../utils/cn";

interface MoviePosterProps {
  src: string | null;
  alt: string;
  /** 바깥 영역의 크기·모양. 이미지는 이 영역을 꽉 채워요. */
  className?: string;
  /** 화면에서 차지할 너비를 브라우저에 알려주는 값이에요. */
  sizes?: string;
  /** 첫 화면에 바로 보이는 큰 이미지에만 켜요. */
  priority?: boolean;
}

/**
 * Vite → Next.js 마이그레이션 지점 ⑤
 *
 * <img>를 next/image로 바꿨어요.
 *   - 화면에 필요한 크기로 줄여서, 브라우저가 지원하는 형식(webp 등)으로 내려줘요.
 *   - 자리를 미리 잡아 두어 이미지가 늦게 와도 주변이 밀리지 않아요.
 *   - 기본적으로 지연 로딩(lazy loading)이에요.
 *
 * 원본 크기를 모르는 외부 이미지라서 fill을 쓰고, 바깥을 relative로 잡아요.
 * 외부 주소를 쓰려면 next.config.ts의 images.remotePatterns에 호스트를 등록해야 해요.
 *
 * 상호작용이 없으므로 Server Component로 남겨뒀어요. (브라우저로 가는 JS 0줄)
 */
export function MoviePoster({
  src,
  alt,
  className,
  sizes = "(max-width: 640px) 100vw, (max-width: 1280px) 33vw, 20vw",
  priority = false,
}: MoviePosterProps) {
  if (!src) {
    return (
      <div
        className={cn(
          "grid place-items-center bg-surface-hover text-xs text-muted",
          className,
        )}
        role="img"
        aria-label={`${alt} (이미지 없음)`}
      >
        이미지 없음
      </div>
    );
  }

  return (
    <div className={cn("relative overflow-hidden", className)}>
      <Image
        src={src}
        alt={alt}
        fill
        sizes={sizes}
        priority={priority}
        className="object-cover"
      />
    </div>
  );
}
