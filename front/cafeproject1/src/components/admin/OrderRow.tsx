"use client";

import type { KeyboardEvent, MouseEvent } from "react";
import { formatDateTime, formatPrice } from "@/lib/format";
import type { Order, OrderItem } from "@/types/order";
import OrderStatusSelect, { type StatusChangeResult } from "./OrderStatusSelect";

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

// 넓은 화면에서는 표의 칸, 좁은 화면에서는 카드 안의 한 조각
const CELL = "block lg:table-cell lg:px-3 lg:py-3";

type Props = {
  order: Order;
  onOpen: (orderId: number) => void;
  onStatusSettled: (orderId: number, result: StatusChangeResult) => void;
};

// 행 어디를 눌러도(또는 포커스 후 Enter) 상세 모달이 열린다
export default function OrderRow({ order, onOpen, onStatusSettled }: Props) {
  function handleClick(e: MouseEvent) {
    if (isInsideControl(e.target)) return;
    onOpen(order.orderId);
  }

  function handleKeyDown(e: KeyboardEvent) {
    if (e.key !== "Enter" || isInsideControl(e.target)) return;
    onOpen(order.orderId);
  }

  const [createdDate, createdTime] = formatDateTime(order.createdAt).split(" ");

  return (
    // 좁은 화면(lg 미만)에서는 행 하나가 카드 하나다. 같은 칸들을 2열 그리드로 다시 놓는다:
    // 주문번호 | 상태 / 이메일 / 배송지 / 상품 | 총액 / 배송일 | 주문시각
    <tr
      onClick={handleClick}
      onKeyDown={handleKeyDown}
      tabIndex={0}
      aria-label={`${order.orderId}번 주문 상세 보기`}
      className={`grid cursor-pointer grid-cols-[1fr_auto] content-start items-center gap-x-3 gap-y-1.5 border-zinc-200 p-4 hover:bg-zinc-50 max-lg:rounded-lg max-lg:border dark:border-zinc-800 focus-visible:outline-2 focus-visible:-outline-offset-2 focus-visible:outline-zinc-900 lg:table-row lg:p-0 dark:hover:bg-zinc-900/60 dark:focus-visible:outline-zinc-100 ${
        order.status === "CANCELED" ? "text-zinc-500 dark:text-zinc-400" : ""
      }`}
    >
      <td className={`${CELL} order-1 font-semibold tabular-nums lg:font-normal`}>
        {order.orderId}
        <span className="lg:hidden">번 주문</span>
      </td>
      <td className={`${CELL} order-3 col-span-2`}>
        {/* 표에서는 칸 폭을 고정해 긴 이메일만 줄을 바꾼다. 고정하지 않으면 표가 넘치거나 다른 행의 이메일까지 접힌다 */}
        <div className="break-all lg:w-40">{order.email}</div>
      </td>
      <td className={`${CELL} order-4 col-span-2 lg:min-w-32`}>
        {order.address}
        <p className="text-xs tabular-nums text-zinc-500">우편번호 {order.zipcode}</p>
      </td>
      <td className={`${CELL} order-7 whitespace-nowrap text-xs tabular-nums text-zinc-500 lg:text-sm lg:text-inherit`}>
        <span className="lg:hidden">배송일 </span>
        {order.deliveryDate}
      </td>
      <td className={`${CELL} order-2 justify-self-end lg:min-w-40`}>
        <OrderStatusSelect
          orderId={order.orderId}
          status={order.status}
          onSettled={(result) => onStatusSettled(order.orderId, result)}
        />
      </td>
      <td className={`${CELL} order-5 lg:min-w-32`}>{summarizeItems(order.items)}</td>
      <td className={`${CELL} order-6 whitespace-nowrap text-right font-medium tabular-nums lg:font-normal`}>
        {formatPrice(order.totalPrice)}
      </td>
      <td className={`${CELL} order-8 whitespace-nowrap text-right text-xs tabular-nums text-zinc-500 lg:whitespace-normal lg:text-left lg:text-sm`}>
        <span className="lg:hidden">주문 </span>
        {/* 넓은 화면에서 칸이 좁으면 날짜와 시각 사이에서만 줄을 바꾼다 */}
        <span className="whitespace-nowrap">{createdDate}</span> <span className="whitespace-nowrap">{createdTime}</span>
      </td>
    </tr>
  );
}
