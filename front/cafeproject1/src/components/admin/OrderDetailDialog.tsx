"use client";

import { useImperativeHandle, useRef, useState, type Ref } from "react";
import { ApiError } from "@/lib/api/client";
import { getAdminOrder } from "@/lib/api/adminOrder";
import { formatDateTime, formatPrice } from "@/lib/format";
import type { Order } from "@/types/order";
import OrderStatusBadge from "./OrderStatusBadge";

export type OrderDetailDialogHandle = {
  open: (orderId: number) => void;
};

const DT = "whitespace-nowrap text-zinc-500";
const NUM = "whitespace-nowrap px-3 py-2 text-right tabular-nums";

type Props = {
  ref: Ref<OrderDetailDialogHandle>;
};

// 목록 전체에 하나만 두고, 행(OrderRow)이 주문번호를 넘겨 연다
// 열 때마다 단건 조회 API로 최신 주문을 불러온다
// 네이티브 <dialog>라 배경 막기, Esc 닫기, 포커스 가두기를 브라우저가 처리한다
export default function OrderDetailDialog({ ref }: Props) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  // 응답이 늦게 온 이전 주문이 새로 연 주문을 덮어쓰지 않게, 마지막으로 연 주문만 반영한다
  const latestRequest = useRef(0);
  const [orderId, setOrderId] = useState<number | null>(null);
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function open(id: number) {
    const request = ++latestRequest.current;
    setOrderId(id);
    setOrder(null);
    setError(null);
    dialogRef.current?.showModal();
    try {
      const result = await getAdminOrder(id);
      if (request === latestRequest.current) setOrder(result);
    } catch (e) {
      if (request !== latestRequest.current) return;
      setError(e instanceof ApiError ? e.message : "주문을 불러오지 못했습니다.");
    }
  }

  function close() {
    dialogRef.current?.close();
  }

  useImperativeHandle(ref, () => ({ open }));

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby="order-detail-title"
      // 배경(dialog 바깥 영역)을 누르면 닫는다. dialog에는 안쪽 여백을 두지 않아서, 내용 영역을 누른 것은 여기에 걸리지 않는다
      onClick={(e) => e.target === e.currentTarget && close()}
      className="m-auto w-[calc(100%-2rem)] max-w-lg rounded-lg border border-zinc-200 bg-background p-0 text-foreground shadow-xl backdrop:bg-black/50 dark:border-zinc-800"
    >
      <div className="flex flex-col gap-5 p-6">
        <div className="flex items-center justify-between gap-3">
          <h2 id="order-detail-title" className="text-lg font-semibold">
            <span className="tabular-nums">{orderId}</span>번 주문
          </h2>
          {order && <OrderStatusBadge status={order.status} />}
        </div>

        {error ? (
          <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
            {error}
          </p>
        ) : !order ? (
          <div aria-busy="true" aria-label="주문 불러오는 중" className="flex flex-col gap-4">
            <div className="h-32 animate-pulse rounded-md bg-zinc-100 dark:bg-zinc-900" />
            <div className="h-28 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
          </div>
        ) : (
          <>
            <dl className="grid grid-cols-[auto_1fr] gap-x-6 gap-y-2 text-sm">
              <dt className={DT}>이메일</dt>
              <dd className="break-all">{order.email}</dd>
              <dt className={DT}>배송지</dt>
              <dd>
                {order.address} <span className="tabular-nums text-zinc-500">({order.zipcode})</span>
              </dd>
              <dt className={DT}>배송일</dt>
              <dd className="tabular-nums">{order.deliveryDate}</dd>
              <dt className={DT}>주문시각</dt>
              <dd className="tabular-nums">{formatDateTime(order.createdAt)}</dd>
              <dt className={DT}>최근 변경</dt>
              <dd className="tabular-nums">{formatDateTime(order.updatedAt)}</dd>
            </dl>

            <div className="overflow-x-auto rounded-lg border border-zinc-200 dark:border-zinc-800">
              <table className="w-full text-left text-sm">
                <thead className="whitespace-nowrap bg-zinc-50 text-xs text-zinc-500 dark:bg-zinc-900">
                  <tr>
                    <th className="px-3 py-2 font-medium">상품</th>
                    <th className="px-3 py-2 text-right font-medium">수량</th>
                    <th className="px-3 py-2 text-right font-medium">단가</th>
                    <th className="px-3 py-2 text-right font-medium">금액</th>
                  </tr>
                </thead>
                <tbody className="divide-y divide-zinc-200 dark:divide-zinc-800">
                  {order.items.map((item) => (
                    <tr key={item.orderItemId}>
                      <td className="px-3 py-2">{item.productName}</td>
                      <td className={NUM}>{item.quantity}</td>
                      <td className={NUM}>{formatPrice(item.unitPrice)}</td>
                      <td className={NUM}>{formatPrice(item.unitPrice * item.quantity)}</td>
                    </tr>
                  ))}
                </tbody>
                <tfoot className="border-t border-zinc-200 bg-zinc-50 dark:border-zinc-800 dark:bg-zinc-900">
                  <tr>
                    <th colSpan={3} className="px-3 py-2 font-medium">
                      총액
                    </th>
                    <td className={`${NUM} font-semibold`}>{formatPrice(order.totalPrice)}</td>
                  </tr>
                </tfoot>
              </table>
            </div>
          </>
        )}

        <button
          type="button"
          onClick={close}
          className="self-end rounded-md border border-zinc-300 px-3 py-2 text-sm hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900"
        >
          닫기
        </button>
      </div>
    </dialog>
  );
}
