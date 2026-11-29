"use client";

import { useEffect } from "react";
import { useRouter } from "next/navigation";
import { useAuthStore } from "../../stores/auth-store";

// 이미 로그인한 사용자가 /login 에 들어오면 홈으로 보내요. (기존 login.tsx의 beforeLoad)
export function GuestOnly({ children }: { children: React.ReactNode }) {
  const router = useRouter();
  const accessToken = useAuthStore((state) => state.accessToken);
  const hasHydrated = useAuthStore((state) => state.hasHydrated);

  useEffect(() => {
    if (hasHydrated && accessToken) router.replace("/");
  }, [hasHydrated, accessToken, router]);

  if (hasHydrated && accessToken) return null;
  return <>{children}</>;
}
