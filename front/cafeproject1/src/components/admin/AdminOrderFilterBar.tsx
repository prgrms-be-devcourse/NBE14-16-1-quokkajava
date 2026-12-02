"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { SEARCH_TYPE_LABEL, type AdminOrderSearchType } from "@/lib/api/adminOrder";
import { ORDER_STATUS_LABEL, type OrderStatus } from "@/types/order";

const STATUSES = Object.keys(ORDER_STATUS_LABEL) as OrderStatus[];
const SEARCH_TYPES = Object.keys(SEARCH_TYPE_LABEL) as AdminOrderSearchType[];

const LABEL = "flex flex-col gap-1 text-xs text-zinc-500";
// dark:[color-scheme:dark]: 다크 모드에서 날짜 입력의 달력 아이콘과 select 화살표가 밝게 보이게 한다
const FIELD =
  "h-9 rounded-md border border-zinc-300 bg-transparent px-3 text-sm text-foreground outline-none focus:ring-2 focus:ring-zinc-200 dark:border-zinc-700 dark:[color-scheme:dark] dark:focus:ring-zinc-800";
const BUTTON = "h-9 whitespace-nowrap rounded-md px-4 text-sm";

type Props = {
  status?: OrderStatus;
  deliveryDate?: string;
  searchType?: AdminOrderSearchType;
  keyword?: string;
};

type Conditions = { status: string; deliveryDate: string; searchType: string; keyword: string };
const EMPTY: Conditions = { status: "", deliveryDate: "", searchType: "", keyword: "" };

// 조건을 고른 뒤 조회 버튼(또는 검색창에서 Enter)으로 적용한다
// (날짜를 키보드로 입력하는 중에는 0002-12-01 같은 중간 값이 생겨서, 바뀔 때마다 조회하지 않는다)
// 조건이 바뀌면 지금 페이지 번호가 의미가 없어지므로 1페이지로 돌아간다
export default function AdminOrderFilterBar({ status, deliveryDate, searchType, keyword }: Props) {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  function apply(next: Conditions) {
    const query = new URLSearchParams(searchParams);
    for (const [key, value] of Object.entries(next)) {
      if (value) query.set(key, value);
      else query.delete(key);
    }
    query.delete("page");
    const qs = query.toString();
    router.push(qs ? `${pathname}?${qs}` : pathname);
  }

  function submit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    const form = new FormData(e.currentTarget);
    const nextKeyword = String(form.get("keyword") ?? "").trim();
    apply({
      status: String(form.get("status") ?? ""),
      deliveryDate: String(form.get("deliveryDate") ?? ""),
      // 검색어가 비면 기준도 지워서 주소에 searchType만 남지 않게 한다
      searchType: nextKeyword ? String(form.get("searchType") ?? "") : "",
      keyword: nextKeyword,
    });
  }

  return (
    // URL이 바뀌면(초기화, 뒤로 가기) 입력칸도 URL 값으로 다시 채운다
    <form
      key={`${status}|${deliveryDate}|${searchType}|${keyword}`}
      role="search"
      aria-label="주문 필터"
      onSubmit={submit}
      className="flex flex-wrap items-end gap-3"
    >
      <label className={LABEL}>
        상태
        <select name="status" defaultValue={status ?? ""} className={FIELD}>
          <option value="">전체</option>
          {STATUSES.map((s) => (
            <option key={s} value={s}>
              {ORDER_STATUS_LABEL[s]}
            </option>
          ))}
        </select>
      </label>
      <label className={LABEL}>
        배송일
        <input type="date" name="deliveryDate" defaultValue={deliveryDate ?? ""} className={FIELD} />
      </label>
      <label className={LABEL}>
        검색 기준
        <select name="searchType" defaultValue={searchType ?? "EMAIL"} className={FIELD}>
          {SEARCH_TYPES.map((t) => (
            <option key={t} value={t}>
              {SEARCH_TYPE_LABEL[t]}
            </option>
          ))}
        </select>
      </label>
      <label className={LABEL}>
        검색어
        <input
          type="search"
          name="keyword"
          defaultValue={keyword ?? ""}
          placeholder="일부만 입력해도 됩니다"
          className={`${FIELD} w-48`}
        />
      </label>
      <button
        type="submit"
        className={`${BUTTON} bg-zinc-900 text-white hover:bg-zinc-700 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300`}
      >
        조회
      </button>
      {(status || deliveryDate || keyword) && (
        <button
          type="button"
          onClick={() => apply(EMPTY)}
          className={`${BUTTON} border border-zinc-300 hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900`}
        >
          초기화
        </button>
      )}
    </form>
  );
}
