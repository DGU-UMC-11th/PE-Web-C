"use client";

import { useEffect, useState, type FormEvent } from "react";
import Link from "next/link";
import { useRouter } from "next/navigation";
import { TextField } from "../../components/form/text-field";
import { useLoginMutation } from "../../hooks/use-login-mutation";
import { useAuthStore } from "../../stores/auth-store";

const EMAIL_REGEX = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;

/**
 * TanStack Router의 beforeLoad에서 하던 "이미 로그인했으면 홈으로" 검사를
 * Next.js에서는 useEffect로 옮겼어요.
 *
 * 토큰은 localStorage에 있어서 서버가 알 수 없어요.
 * 그래서 서버에서 막는 대신, 브라우저에서 복원이 끝난 뒤에 판단해요.
 * (토큰이 "유효한지"는 내 정보 API가 확인해요. 여기는 폼 접근만 막아요)
 */
export function LoginScreen() {
  const router = useRouter();
  const accessToken = useAuthStore((state) => state.accessToken);
  const hasHydrated = useAuthStore((state) => state.hasHydrated);

  const [form, setForm] = useState({ email: "", password: "" });
  const loginMutation = useLoginMutation();

  useEffect(() => {
    if (hasHydrated && accessToken) {
      router.replace("/");
    }
  }, [hasHydrated, accessToken, router]);

  const isEmailValid = EMAIL_REGEX.test(form.email.trim());
  const isPasswordFilled = form.password.length > 0;
  const showEmailError = form.email.length > 0 && !isEmailValid;

  const canSubmit = isEmailValid && isPasswordFilled;

  const handleChangeField = (key: "email" | "password", value: string) => {
    setForm((prev) => ({ ...prev, [key]: value }));
  };

  const handleSubmit = (event: FormEvent<HTMLFormElement>) => {
    event.preventDefault();
    if (!canSubmit || loginMutation.isPending) return;

    loginMutation.mutate({
      email: form.email.trim(),
      password: form.password,
    });
  };

  return (
    <main className="mx-auto flex w-full max-w-[1440px] flex-1 justify-center px-4 py-12 sm:px-6 lg:px-20">
      <form
        onSubmit={handleSubmit}
        noValidate
        className="flex w-full max-w-[420px] flex-col gap-5 rounded-2xl border border-border bg-surface p-7"
      >
        <div className="flex flex-col gap-1.5">
          <h1 className="text-[28px] font-bold tracking-[-1px] text-ink">
            로그인
          </h1>
          <p className="text-sm text-secondary">
            평점을 남기려면 로그인이 필요해요.
          </p>
        </div>

        <TextField
          label="이메일"
          type="email"
          autoComplete="email"
          placeholder="movie@umc.com"
          value={form.email}
          onChange={(event) => handleChangeField("email", event.target.value)}
          errorMessage={showEmailError ? "이메일 형식이 올바르지 않아요." : null}
        />

        <TextField
          label="비밀번호"
          type="password"
          autoComplete="current-password"
          placeholder="비밀번호를 입력해 주세요"
          value={form.password}
          onChange={(event) => handleChangeField("password", event.target.value)}
        />

        <button
          type="submit"
          disabled={!canSubmit || loginMutation.isPending}
          className="mt-1 flex h-[50px] items-center justify-center rounded-[10px] bg-accent text-sm font-extrabold text-white disabled:bg-accent-disabled"
        >
          {loginMutation.isPending ? "로그인 중" : "로그인"}
        </button>

        <p className="text-center text-xs text-secondary">
          아직 계정이 없으신가요?{" "}
          <Link href="/signup" className="font-bold text-accent">
            회원가입
          </Link>
        </p>
      </form>
    </main>
  );
}
