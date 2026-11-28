"use client";

import { createContext, useEffect, useState, type ReactNode } from "react";
import { QueryClient, QueryClientProvider } from "@tanstack/react-query";
import { ReactQueryDevtools } from "@tanstack/react-query-devtools";
import { FAVORITES_QUERY_KEY } from "../api/favorites/favorites";
import { useAuthStore } from "../stores/auth-store";

export const AuthReadyContext = createContext(false);

export function Providers({ children }: { children: ReactNode }) {
  const [queryClient] = useState(() => new QueryClient({
    defaultOptions: { queries: { staleTime: 60_000 } },
  }));
  const [authReady, setAuthReady] = useState(false);

  useEffect(() => {
    const unsubscribe = useAuthStore.subscribe(({ accessToken }, previous) => {
      if (!previous.accessToken || previous.accessToken === accessToken) return;
      queryClient.removeQueries({ queryKey: ["members"] });
      queryClient.removeQueries({ queryKey: FAVORITES_QUERY_KEY });
    });
    void Promise.resolve(useAuthStore.persist.rehydrate()).then(() => setAuthReady(true));
    return unsubscribe;
  }, [queryClient]);

  return (
    <QueryClientProvider client={queryClient}>
      <AuthReadyContext.Provider value={authReady}>{children}</AuthReadyContext.Provider>
      <ReactQueryDevtools initialIsOpen={false} />
    </QueryClientProvider>
  );
}
