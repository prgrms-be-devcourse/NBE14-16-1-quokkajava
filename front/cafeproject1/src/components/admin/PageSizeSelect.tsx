"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { PAGE_SIZES } from "@/lib/api/adminOrder";

// 크기를 바꾸면 지금 페이지 번호가 의미가 없어지므로 1페이지로 돌아간다
export default function PageSizeSelect({ size }: { size: number }) {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  function change(next: string) {
    const query = new URLSearchParams(searchParams);
    query.set("size", next);
    query.delete("page");
    router.push(`${pathname}?${query}`);
  }

  return (
    <select
      aria-label="페이지당 주문 수"
      value={size}
      onChange={(e) => change(e.target.value)}
      className="h-8 rounded-md border border-zinc-300 bg-transparent px-2 text-sm outline-none focus:ring-2 focus:ring-zinc-200 dark:border-zinc-700 dark:[color-scheme:dark] dark:focus:ring-zinc-800"
    >
      {PAGE_SIZES.map((n) => (
        <option key={n} value={n}>
          {n}개씩
        </option>
      ))}
    </select>
  );
}
