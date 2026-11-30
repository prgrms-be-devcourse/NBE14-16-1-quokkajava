"use client";

import { useRouter } from "next/navigation";
import { useTransition } from "react";
import { ApiError } from "@/lib/api/client";
import { changeOnSale } from "@/lib/api/product";

type Props = {
  id: number;
  name: string;
  onSale: boolean;
};

// 판매중 ↔ 판매중지 전환. 삭제도 이 버튼(판매중지)으로 대신한다 (팀 결정)
export default function OnSaleToggle({ id, name, onSale }: Props) {
  const router = useRouter();
  const [pending, startTransition] = useTransition();

  function handleClick() {
    if (onSale && !window.confirm(`"${name}"을(를) 판매중지할까요?\n고객 상품 목록에서 보이지 않게 됩니다.`)) {
      return;
    }
    startTransition(async () => {
      try {
        await changeOnSale(id, !onSale);
        router.refresh();
      } catch (e) {
        window.alert(e instanceof ApiError ? e.message : "판매 상태를 바꾸지 못했습니다.");
      }
    });
  }

  return (
    <button
      type="button"
      onClick={handleClick}
      disabled={pending}
      className={
        onSale
          ? "whitespace-nowrap rounded-md border border-red-300 px-3 py-1 text-xs text-red-600 hover:bg-red-50 disabled:opacity-50 dark:border-red-800 dark:text-red-400 dark:hover:bg-red-950"
          : "whitespace-nowrap rounded-md border border-zinc-300 px-3 py-1 text-xs hover:bg-zinc-100 disabled:opacity-50 dark:border-zinc-700 dark:hover:bg-zinc-900"
      }
    >
      {pending ? "처리 중…" : onSale ? "판매중지" : "판매재개"}
    </button>
  );
}
