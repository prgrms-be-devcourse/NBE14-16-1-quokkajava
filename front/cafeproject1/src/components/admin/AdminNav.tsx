"use client";

import Link from "next/link";
import { usePathname } from "next/navigation";

// 관리 메뉴. 주문 관리 등 다른 관리자 화면이 생기면 여기에 추가한다
const MENUS = [
  { href: "/admin/products", label: "상품 관리" },
  { href: "/admin/orders", label: "주문 관리" },
];

export default function AdminNav() {
  return <AdminNavView pathname={usePathname()} />;
}

// 동적 경로에서는 주소를 읽는 동안 Suspense로 감싸야 해서, 그동안 보여줄 정적 메뉴로도 쓴다
export function AdminNavView({ pathname }: { pathname: string | null }) {
  return (
    <nav aria-label="관리자 메뉴" className="flex items-center gap-1 border-b border-zinc-200 dark:border-zinc-800">
      <span className="mr-3 text-xs font-semibold uppercase tracking-wide text-zinc-400">관리자</span>
      {MENUS.map((m) => {
        const active = pathname?.startsWith(m.href) ?? false;
        return (
          <Link
            key={m.href}
            href={m.href}
            aria-current={active ? "page" : undefined}
            className={`-mb-px border-b-2 px-3 py-2 text-sm ${
              active
                ? "border-zinc-900 font-medium dark:border-zinc-100"
                : "border-transparent text-zinc-500 hover:text-zinc-900 dark:hover:text-zinc-100"
            }`}
          >
            {m.label}
          </Link>
        );
      })}
    </nav>
  );
}
