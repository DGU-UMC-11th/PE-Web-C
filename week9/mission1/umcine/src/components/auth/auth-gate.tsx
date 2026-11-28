"use client";

import { useRouter } from "next/navigation";
import { useContext, useEffect, type ReactNode } from "react";
import { AuthReadyContext } from "../../app/providers";
import { useAuthStore } from "../../stores/auth-store";

export function AuthGate({ children, guestOnly = false }: { children: ReactNode; guestOnly?: boolean }) {
  const router = useRouter();
  const authReady = useContext(AuthReadyContext);
  const accessToken = useAuthStore((state) => state.accessToken);
  const hasAccess = guestOnly ? !accessToken : Boolean(accessToken);

  useEffect(() => {
    if (authReady && !hasAccess) {
      router.replace(guestOnly ? "/" : "/login");
    }
  }, [guestOnly, hasAccess, authReady, router]);

  if (!authReady || !hasAccess) {
    return <main className="flex flex-1 items-center justify-center" role="status">로그인 상태를 확인하는 중이에요.</main>;
  }

  return children;
}
