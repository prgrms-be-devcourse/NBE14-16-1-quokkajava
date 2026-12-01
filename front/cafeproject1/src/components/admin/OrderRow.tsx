"use client";

import type { KeyboardEvent, MouseEvent } from "react";
import { formatDateTime, formatPrice } from "@/lib/format";
import type { Order, OrderItem, OrderStatus } from "@/types/order";
import OrderStatusSelect from "./OrderStatusSelect";

// 예: "에티오피아 예가체프 ×2 외 1건"
function summarizeItems(items: OrderItem[]): string {
  if (items.length === 0) return "-";
  const [first, ...rest] = items;
  const head = `${first.productName} ×${first.quantity}`;
  return rest.length > 0 ? `${head} 외 ${rest.length}건` : head;
}

// 행 안의 컨트롤(상태 select, 취소 확인 버튼)은 행 클릭으로 치지 않는다
function isInsideControl(target: EventTarget): boolean {
  return target instanceof Element && target.closest("select, button, a") !== null;
}

type Props = {
  order: Order;
  onOpen: (orderId: number) => void;
  onStatusChanged: (orderId: number, status: OrderStatus) => void;
};

// 행 어디를 눌러도(또는 포커스 후 Enter) 상세 모달이 열린다
export default function OrderRow({ order, onOpen, onStatusChanged }: Props) {
  function handleClick(e: MouseEvent) {
    if (isInsideControl(e.target)) return;
    onOpen(order.orderId);
  }

  function handleKeyDown(e: KeyboardEvent) {
    if (e.key !== "Enter" || isInsideControl(e.target)) return;
    onOpen(order.orderId);
  }

  return (
    <tr
      onClick={handleClick}
      onKeyDown={handleKeyDown}
      tabIndex={0}
      aria-label={`${order.orderId}번 주문 상세 보기`}
      className={`cursor-pointer hover:bg-zinc-50 focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-zinc-900 dark:hover:bg-zinc-900/60 dark:focus-visible:outline-zinc-100 ${
        order.status === "CANCELED" ? "text-zinc-500 dark:text-zinc-400" : ""
      }`}
    >
      <td className="px-4 py-3 tabular-nums">{order.orderId}</td>
      <td className="whitespace-nowrap px-4 py-3">{order.email}</td>
      <td className="min-w-48 px-4 py-3">
        {order.address}
        <p className="text-xs tabular-nums text-zinc-500">우편번호 {order.zipcode}</p>
      </td>
      <td className="whitespace-nowrap px-4 py-3 tabular-nums">{order.deliveryDate}</td>
      <td className="min-w-40 px-4 py-3">
        <OrderStatusSelect
          orderId={order.orderId}
          status={order.status}
          onSettled={(changed) => changed && onStatusChanged(order.orderId, changed)}
        />
      </td>
      <td className="min-w-40 px-4 py-3">{summarizeItems(order.items)}</td>
      <td className="whitespace-nowrap px-4 py-3 text-right tabular-nums">{formatPrice(order.totalPrice)}</td>
      <td className="whitespace-nowrap px-4 py-3 tabular-nums text-zinc-500">{formatDateTime(order.createdAt)}</td>
    </tr>
  );
}
