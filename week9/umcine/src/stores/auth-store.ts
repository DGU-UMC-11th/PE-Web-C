"use client";

import { create } from "zustand";
import { createJSONStorage, persist } from "zustand/middleware";

/**
 * Vite → Next.js 마이그레이션 지점 ②
 *
 * localStorage는 브라우저에만 있어요. Next.js는 첫 HTML을 서버에서 만들기 때문에
 * 그냥 persist를 쓰면 "서버가 그린 화면(토큰 없음)"과
 * "브라우저가 그린 화면(토큰 있음)"이 달라져서 hydration 불일치 경고가 떠요.
 *
 * 그래서 skipHydration으로 자동 복원을 끄고, 브라우저에서만 직접 복원해요.
 * (복원 호출은 app/providers.tsx의 useEffect 안에서 해요)
 * 복원이 끝났는지를 hasHydrated로 들고 있어서, 화면은 그때까지 기다릴 수 있어요.
 */
interface AuthStore {
  accessToken: string | null;
  setAccessToken: (accessToken: string | null) => void;
  hasHydrated: boolean;
  setHasHydrated: (hasHydrated: boolean) => void;
}

export const useAuthStore = create<AuthStore>()(
  persist(
    (set) => ({
      accessToken: null,
      setAccessToken: (accessToken) => set({ accessToken }),
      hasHydrated: false,
      setHasHydrated: (hasHydrated) => set({ hasHydrated }),
    }),
    {
      name: "umcine-auth-store",
      storage: createJSONStorage(() => localStorage),
      partialize: (state) => ({ accessToken: state.accessToken }),
      skipHydration: true,
      onRehydrateStorage: () => (state) => {
        state?.setHasHydrated(true);
      },
    },
  ),
);
