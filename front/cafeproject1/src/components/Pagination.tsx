import Link from "next/link";
import { pageWindow } from "@/lib/pagination";

type Props = {
  // 1부터 시작하는 현재 페이지
  page: number;
  totalPages: number;
  // 페이지 번호(1부터) → 이동할 주소
  hrefFor: (page: number) => string;
};

const ITEM = "flex h-9 min-w-9 items-center justify-center rounded-md px-3 text-sm";
const LINK = `${ITEM} border border-zinc-300 hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900`;
const CURRENT = `${ITEM} bg-zinc-900 text-white dark:bg-zinc-100 dark:text-zinc-900`;
const DISABLED = `${ITEM} border border-zinc-200 text-zinc-300 dark:border-zinc-800 dark:text-zinc-700`;

// 번호형 페이지네이션 (링크로 이동 → 페이지마다 주소가 생겨 공유·뒤로가기가 된다, #199)
export default function Pagination({ page, totalPages, hrefFor }: Props) {
  if (totalPages <= 1) return null;

  return (
    <nav aria-label="페이지" className="flex flex-wrap items-center justify-center gap-1">
      {page > 1 ? (
        <Link href={hrefFor(page - 1)} className={LINK} rel="prev">
          이전
        </Link>
      ) : (
        <span className={DISABLED} aria-disabled="true">
          이전
        </span>
      )}

      {pageWindow(page, totalPages).map((n) =>
        n === page ? (
          <span key={n} className={CURRENT} aria-current="page">
            {n}
          </span>
        ) : (
          <Link key={n} href={hrefFor(n)} className={LINK}>
            {n}
          </Link>
        ),
      )}

      {page < totalPages ? (
        <Link href={hrefFor(page + 1)} className={LINK} rel="next">
          다음
        </Link>
      ) : (
        <span className={DISABLED} aria-disabled="true">
          다음
        </span>
      )}
    </nav>
  );
}
