"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { ApiError } from "@/lib/api/client";
import { changeOrderStatus } from "@/lib/api/adminOrder";
import { ORDER_STATUS_LABEL, type OrderStatus } from "@/types/order";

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
};

// 현재 상태와 바꿀 수 있는 상태만 옵션으로 보여준다. 취소는 되돌릴 수 없어서 한 번 더 확인받는다
export default function OrderStatusSelect({ orderId, status }: Props) {
  const router = useRouter();
  const [pending, startTransition] = useTransition();
  const [selected, setSelected] = useState<OrderStatus | null>(null);
  const [error, setError] = useState<string | null>(null);

  const options = ALLOWED_NEXT[status];
  if (options.length === 0) return <>{ORDER_STATUS_LABEL[status]}</>;

  function submit(target: OrderStatus) {
    setError(null);
    startTransition(async () => {
      try {
        await changeOrderStatus(orderId, target);
      } catch (e) {
        setError(e instanceof ApiError ? e.message : "주문 상태를 바꾸지 못했습니다.");
      }
      // 성공이든 409(다른 곳에서 이미 바뀜)든 현재 상태로 다시 그린다
      setSelected(null);
      router.refresh();
    });
  }

  function handleChange(target: OrderStatus) {
    if (target === status) return;
    setSelected(target);
    if (target !== "CANCELED") submit(target);
  }

  const confirmingCancel = selected === "CANCELED" && !pending;

  return (
    <div>
      <select
        aria-label={`${orderId}번 주문 상태`}
        value={selected ?? status}
        onChange={(e) => handleChange(e.target.value as OrderStatus)}
        disabled={pending || confirmingCancel}
      >
        {[status, ...options].map((s) => (
          <option key={s} value={s}>
            {ORDER_STATUS_LABEL[s]}
          </option>
        ))}
      </select>
      {confirmingCancel && (
        <span>
          취소할까요?
          <button type="button" onClick={() => submit("CANCELED")}>
            확인
          </button>
          <button type="button" onClick={() => setSelected(null)}>
            돌아가기
          </button>
        </span>
      )}
      {pending && <span>처리 중…</span>}
      {error && <span role="alert">{error}</span>}
    </div>
  );
}
