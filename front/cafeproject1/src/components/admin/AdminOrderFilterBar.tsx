"use client";

import { usePathname, useRouter, useSearchParams } from "next/navigation";
import { ORDER_STATUS_LABEL, type OrderStatus } from "@/types/order";

const STATUSES = Object.keys(ORDER_STATUS_LABEL) as OrderStatus[];

type Props = {
  status?: OrderStatus;
  deliveryDate?: string;
};

// 조건을 고른 뒤 조회 버튼으로 적용한다
// (날짜를 키보드로 입력하는 중에는 0002-12-01 같은 중간 값이 생겨서, 바뀔 때마다 조회하지 않는다)
// 조건이 바뀌면 지금 페이지 번호가 의미가 없어지므로 1페이지로 돌아간다
export default function AdminOrderFilterBar({ status, deliveryDate }: Props) {
  const router = useRouter();
  const pathname = usePathname();
  const searchParams = useSearchParams();

  function apply(next: { status: string; deliveryDate: string }) {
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
    apply({ status: String(form.get("status") ?? ""), deliveryDate: String(form.get("deliveryDate") ?? "") });
  }

  return (
    // URL이 바뀌면(초기화, 뒤로 가기) 입력칸도 URL 값으로 다시 채운다
    <form key={`${status}|${deliveryDate}`} role="search" aria-label="주문 필터" onSubmit={submit}>
      <label>
        상태{" "}
        <select name="status" defaultValue={status ?? ""}>
          <option value="">전체</option>
          {STATUSES.map((s) => (
            <option key={s} value={s}>
              {ORDER_STATUS_LABEL[s]}
            </option>
          ))}
        </select>
      </label>{" "}
      <label>
        배송일 <input type="date" name="deliveryDate" defaultValue={deliveryDate ?? ""} />
      </label>{" "}
      <button type="submit">조회</button>{" "}
      {(status || deliveryDate) && (
        <button type="button" onClick={() => apply({ status: "", deliveryDate: "" })}>
          초기화
        </button>
      )}
    </form>
  );
}
