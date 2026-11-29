import type { Metadata } from "next";
import { MyInfoEditScreen } from "../../../screens/members/my-info-edit-screen";

export const metadata: Metadata = {
  title: "내 정보 수정",
  description: "닉네임을 변경해요.",
};

export default function MeEditPage() {
  return <MyInfoEditScreen />;
}
