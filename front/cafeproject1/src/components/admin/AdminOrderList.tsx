"use client";

import { useEffect, useRef, useState } from "react";
import { ORDER_STATUS_LABEL, type Order, type OrderStatus } from "@/types/order";
import OrderDetailDialog, { type OrderDetailDialogHandle } from "./OrderDetailDialog";
import OrderRow from "./OrderRow";

const COLUMNS = [
  { label: "주문번호" },
  { label: "이메일" },
  { label: "배송지" },
  { label: "배송일" },
  { label: "상태" },
  { label: "상품" },
  { label: "총액", className: "text-right" },
  { label: "주문시각" },
];

// 성공 알림이 떠 있는 시간
const NOTICE_MS = 4000;

// 주문 표와 상세 모달 하나. 모달은 표 바깥에 둬서 표 안에 표가 중첩되지 않게 한다
export default function AdminOrderList({ orders }: { orders: Order[] }) {
  const dialogRef = useRef<OrderDetailDialogHandle>(null);
  const openDetail = (orderId: number) => dialogRef.current?.open(orderId);

  // 상태 변경 성공 알림. 화면 아래에 띄워서 표가 밀리지 않게 하고, 잠시 뒤 지운다
  const [notice, setNotice] = useState<string | null>(null);
  useEffect(() => {
    if (!notice) return;
    const timer = setTimeout(() => setNotice(null), NOTICE_MS);
    return () => clearTimeout(timer);
  }, [notice]);

  function notifyStatusChanged(orderId: number, status: OrderStatus) {
    setNotice(`${orderId}번 주문 상태를 바꿨습니다: ${ORDER_STATUS_LABEL[status]}`);
  }

  return (
    <>
      {/* 좁은 화면(lg 미만)에서는 표를 풀어 주문마다 카드로 보여 준다. 칸 배치는 OrderRow에 있다 */}
      <div className="overflow-x-auto rounded-lg border border-zinc-200 dark:border-zinc-800">
        <table className="block w-full text-left text-sm lg:table">
          <thead className="hidden whitespace-nowrap bg-zinc-50 text-xs text-zinc-500 lg:table-header-group dark:bg-zinc-900">
            <tr>
              {COLUMNS.map((c) => (
                <th key={c.label} className={`px-3 py-3 font-medium ${c.className ?? ""}`}>
                  {c.label}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="block divide-y divide-zinc-200 border-zinc-200 lg:table-row-group lg:border-t dark:divide-zinc-800 dark:border-zinc-800">
            {orders.map((order) => (
              <OrderRow key={order.orderId} order={order} onOpen={openDetail} onStatusChanged={notifyStatusChanged} />
            ))}
          </tbody>
        </table>
      </div>
      <OrderDetailDialog ref={dialogRef} />
      {/* 알림 영역은 항상 두고 문구만 바꿔야 화면 낭독기가 읽는다 */}
      <div role="status" className="pointer-events-none fixed inset-x-0 bottom-6 z-10 flex justify-center px-4">
        {notice && (
          <p className="rounded-md bg-zinc-900 px-4 py-2 text-sm text-white shadow-lg dark:bg-zinc-100 dark:text-zinc-900">
            {notice}
          </p>
        )}
      </div>
    </>
  );
}
