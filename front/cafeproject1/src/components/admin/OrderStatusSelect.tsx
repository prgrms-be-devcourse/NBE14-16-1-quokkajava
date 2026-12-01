"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { ApiError } from "@/lib/api/client";
import { changeOrderStatus } from "@/lib/api/adminOrder";
import { ORDER_STATUS_LABEL, type OrderStatus } from "@/types/order";
import OrderStatusBadge, { ORDER_STATUS_TONE } from "./OrderStatusBadge";

const BTN = "whitespace-nowrap rounded-md border px-2 py-1 text-xs";
const NEUTRAL = `${BTN} border-zinc-300 text-foreground hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900`;
const DANGER = `${BTN} border-red-300 text-red-600 hover:bg-red-50 dark:border-red-800 dark:text-red-400 dark:hover:bg-red-950`;

// 백엔드 OrderStatus.canStatusBeChanged와 같은 규칙. 관리자는 PREPARING까지 취소할 수 있다
const ALLOWED_NEXT: Record<OrderStatus, OrderStatus[]> = {
  ORDERED: ["PREPARING", "CANCELED"],
  PREPARING: ["SHIPPING", "CANCELED"],
  SHIPPING: ["DELIVERED"],
  DELIVERED: [],
  CANCELED: [],
};

type Props = {
  orderId: number;
  status: OrderStatus;
  // 변경 요청이 끝나면 부른다. 성공이면 바뀐 상태, 실패면 null
  onSettled?: (changed: OrderStatus | null) => void;
};

// 현재 상태와 바꿀 수 있는 상태만 옵션으로 보여준다. 취소는 되돌릴 수 없어서 한 번 더 확인받는다
export default function OrderStatusSelect({ orderId, status, onSettled }: Props) {
  const router = useRouter();
  const [pending, startTransition] = useTransition();
  // 고른 상태. from은 고를 때의 현재 상태이고, 목록이 새 상태로 다시 그려져 status가 바뀌면 이 선택은 저절로 무시된다
  // (변경에 성공한 뒤 선택을 바로 지우면, 새 상태가 도착하기 전까지 select가 잠깐 이전 상태로 돌아가 깜빡인다)
  const [choice, setChoice] = useState<{ from: OrderStatus; to: OrderStatus; submitted: boolean } | null>(null);
  const [error, setError] = useState<string | null>(null);

  const options = ALLOWED_NEXT[status];
  if (options.length === 0) return <OrderStatusBadge status={status} />;

  const active = choice && choice.from === status ? choice : null;
  const shown = active ? active.to : status;

  function submit(target: OrderStatus) {
    setError(null);
    setChoice({ from: status, to: target, submitted: true });
    startTransition(async () => {
      let changed: OrderStatus | null = null;
      try {
        await changeOrderStatus(orderId, target);
        changed = target;
      } catch (e) {
        setError(e instanceof ApiError ? e.message : "주문 상태를 바꾸지 못했습니다.");
      }
      // 실패하면 고르기 전 상태로 되돌린다
      if (!changed) setChoice(null);
      // 성공이든 409(다른 곳에서 이미 바뀜)든 현재 상태로 다시 그린다
      router.refresh();
      onSettled?.(changed);
    });
  }

  function handleChange(target: OrderStatus) {
    if (target === status) return;
    if (target === "CANCELED") setChoice({ from: status, to: target, submitted: false });
    else submit(target);
  }

  const confirmingCancel = active?.to === "CANCELED" && !active.submitted;

  return (
    <div className="flex flex-col items-start gap-1">
      {confirmingCancel ? (
        // 확인 버튼을 select 자리에 같은 높이로 둬서 행 높이가 바뀌지 않게 한다
        <span role="group" aria-label={`${orderId}번 주문 취소 확인`} className="flex h-7 items-center gap-1">
          <button type="button" onClick={() => submit("CANCELED")} className={DANGER}>
            취소 확인
          </button>
          <button type="button" onClick={() => setChoice(null)} className={NEUTRAL}>
            돌아가기
          </button>
        </span>
      ) : (
        <select
          aria-label={`${orderId}번 주문 상태`}
          value={shown}
          onChange={(e) => handleChange(e.target.value as OrderStatus)}
          disabled={pending}
          aria-busy={pending}
          className={`h-7 cursor-pointer rounded-full pl-2 pr-1 text-xs outline-none focus:ring-2 focus:ring-zinc-300 disabled:cursor-wait disabled:opacity-100 dark:[color-scheme:dark] dark:focus:ring-zinc-700 ${ORDER_STATUS_TONE[shown]}`}
        >
          {[status, ...options].map((s) => (
            <option key={s} value={s}>
              {ORDER_STATUS_LABEL[s]}
            </option>
          ))}
        </select>
      )}
      {pending && <span className="sr-only">처리 중…</span>}
      {error && (
        <span role="alert" className="text-xs text-red-600 dark:text-red-400">
          {error}
        </span>
      )}
    </div>
  );
}
