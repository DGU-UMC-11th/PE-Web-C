import type { Metadata } from "next";
import { LoginScreen } from "../../screens/auth/login-screen";

export const metadata: Metadata = {
  title: "로그인",
  description: "UMCine에 로그인해 평점을 남겨보세요.",
};

export default function LoginPage() {
  return <LoginScreen />;
}
