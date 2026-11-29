import type { Metadata } from "next";
import { SignupScreen } from "../../screens/auth/signup-screen";

export const metadata: Metadata = {
  title: "회원가입",
  description: "이메일과 닉네임으로 UMCine 계정을 만들어요.",
};

export default function SignupPage() {
  return <SignupScreen />;
}
