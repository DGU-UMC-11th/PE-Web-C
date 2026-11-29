"use client";

import { useEffect, type ReactNode } from "react";
import { useRouter } from "next/navigation";
import { useAuthStore } from "../../stores/auth-store";

/**
 * TanStack Router: routes/_authenticated.tsx (beforeLoad + redirect)
 * Next.js:         app/me/layout.tsx
 *
 * 폴더 하나에 layout.tsx를 두면 그 아래 모든 페이지(/me, /me/edit)를 감싸요.
 * TanStack Router에서는 주소에 나타나지 않는 `_authenticated` 폴더가 필요했지만,
 * Next.js에서는 /me 폴더 자체가 그 역할을 해요.
 *
 * 토큰은 localStorage에 있어서 서버가 알 수 없어요.
 * 그래서 서버에서 막는 beforeLoad 대신, 복원이 끝난 뒤 브라우저에서 돌려보내요.
 * 아래 페이지들(page.tsx)은 Server Component 그대로예요 — children으로 받으니까요.
 */
export default function MeLayout({ children }: { children: ReactNode }) {
  const router = useRouter();
  const accessToken = useAuthStore((state) => state.accessToken);
  const hasHydrated = useAuthStore((state) => state.hasHydrated);

  useEffect(() => {
    if (hasHydrated && !accessToken) {
      router.replace("/login");
    }
  }, [hasHydrated, accessToken, router]);

  const content = !hasHydrated ? (
    <p className="py-16 text-center text-muted" aria-busy="true">
      로그인 상태를 확인하는 중이에요.
    </p>
  ) : !accessToken ? (
    // 곧 /login으로 이동해요. 그 사이에 내용이 반짝 보이지 않게 비워 둬요.
    null
  ) : (
    children
  );

  return (
    <div className="mx-auto flex w-full max-w-[1440px] flex-1 justify-center px-4 py-12 sm:px-6 lg:px-20">
      {content}
    </div>
  );
}
