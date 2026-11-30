import { Suspense } from "react";
import AdminNav, { AdminNavView } from "@/components/admin/AdminNav";

// 관리자 화면 공통 레이아웃: 상단에 관리 메뉴
export default function AdminLayout({ children }: LayoutProps<"/admin">) {
  return (
    <div className="flex flex-col gap-6">
      <Suspense fallback={<AdminNavView pathname={null} />}>
        <AdminNav />
      </Suspense>
      {children}
    </div>
  );
}
