"use client";

import { useEffect, useState, type ReactNode } from "react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";
import { useAuthStore } from "../stores/auth-store";

/**
 * Vite → Next.js 마이그레이션 지점 ③
 *
 * 기존 main.tsx가 하던 일(QueryClientProvider, 전역 설정)을 여기로 옮겼어요.
 * RouterProvider는 Next.js가 라우팅을 맡으니 사라졌어요.
 *
 * QueryClient는 useState로 한 번만 만들어요.
 * 모듈 최상단에서 만들면 서버에서는 모든 사용자가 같은 캐시를 공유하게 돼요.
 */
const ONE_MINUTE = 60 * 1000;

export function Providers({ children }: { children: ReactNode }) {
  const [queryClient] = useState(
    () =>
      new QueryClient({
        defaultOptions: {
          queries: { staleTime: ONE_MINUTE },
        },
      }),
  );

  // localStorage는 브라우저에만 있으므로, 마운트된 뒤에 토큰을 복원해요.
  useEffect(() => {
    const rehydrated = useAuthStore.persist.rehydrate();
    void Promise.resolve(rehydrated).finally(() => {
      useAuthStore.getState().setHasHydrated(true);
    });
  }, []);

  return (
    <QueryClientProvider client={queryClient}>
      {children}
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  );
}
