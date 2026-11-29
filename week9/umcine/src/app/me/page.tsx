import type { Metadata } from "next";
import { MyPageScreen } from "../../screens/members/my-page-screen";

export const metadata: Metadata = {
  title: "마이페이지",
  description: "내 정보와 즐겨찾기한 영화를 확인해요.",
};

export default function MePage() {
  return <MyPageScreen />;
}
