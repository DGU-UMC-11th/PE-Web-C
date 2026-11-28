import { LoginPage } from "../../features/auth/login-page";
import { AuthGate } from "../../components/auth/auth-gate";

export default function Login() {
  return <AuthGate guestOnly><LoginPage /></AuthGate>;
}
