"use client";

import { useEffect, useRef, useState } from "react";
import { ORDER_STATUS_LABEL, type Order } from "@/types/order";
import OrderDetailDialog, { type OrderDetailDialogHandle } from "./OrderDetailDialog";
import OrderRow from "./OrderRow";
import type { StatusChangeResult } from "./OrderStatusSelect";

// 넓은 화면의 표는 칸 폭을 미리 정한다(table-fixed). 내용 길이로 폭을 정하면 긴 값 하나가 표를 본문 밖으로 밀어낸다
// 폭이 없는 칸(배송지)이 남는 폭을 갖는다. 이메일, 배송지, 상품은 길면 칸 안에서 줄을 바꾼다
const COLUMNS = [
  { label: "주문번호", className: "lg:w-16" },
  { label: "이메일", className: "lg:w-[170px]" },
  { label: "배송지" },
  { label: "배송일", className: "lg:w-24" },
  // 취소 확인 버튼 두 개가 들어가는 폭
  { label: "상태", className: "lg:w-40" },
  { label: "상품", className: "lg:w-[150px]" },
  { label: "총액", className: "text-right lg:w-28" },
  { label: "주문시각", className: "lg:w-24" },
];

// 알림이 떠 있는 시간. 오류는 읽을 시간을 더 준다
const NOTICE_MS = { success: 4000, error: 7000 };

type Notice = { tone: "success" | "error"; text: string };

// 주문 표와 상세 모달 하나. 모달은 표 바깥에 둬서 표 안에 표가 중첩되지 않게 한다
export default function AdminOrderList({ orders }: { orders: Order[] }) {
  const dialogRef = useRef<OrderDetailDialogHandle>(null);
  const openDetail = (orderId: number) => dialogRef.current?.open(orderId);

  // 상태 변경 결과 알림(성공·실패). 화면 아래에 띄워서 표가 밀리지 않게 하고, 잠시 뒤 지운다
  const [notice, setNotice] = useState<Notice | null>(null);
  useEffect(() => {
    if (!notice) return;
    const timer = setTimeout(() => setNotice(null), NOTICE_MS[notice.tone]);
    return () => clearTimeout(timer);
  }, [notice]);

  function notifyStatusSettled(orderId: number, result: StatusChangeResult) {
    setNotice(
      "changed" in result
        ? { tone: "success", text: `${orderId}번 주문 상태를 바꿨습니다: ${ORDER_STATUS_LABEL[result.changed]}` }
        : { tone: "error", text: `${orderId}번 주문: ${result.error}` },
    );
  }

  return (
    <>
      {/* 좁은 화면(lg 미만)에서는 표를 풀어 주문마다 카드로 보여 준다(sm 이상은 2열). 칸 배치는 OrderRow에 있다 */}
      <div className="border-zinc-200 lg:overflow-x-auto lg:rounded-lg lg:border dark:border-zinc-800">
        <table className="block w-full text-left text-sm lg:table lg:table-fixed">
          <thead className="hidden whitespace-nowrap bg-zinc-50 text-xs text-zinc-500 lg:table-header-group dark:bg-zinc-900">
            <tr>
              {COLUMNS.map((c) => (
                <th key={c.label} className={`px-3 py-3 font-medium ${c.className ?? ""}`}>
                  {c.label}
                </th>
              ))}
            </tr>
          </thead>
          <tbody className="grid gap-3 divide-zinc-200 border-zinc-200 sm:grid-cols-2 lg:table-row-group lg:divide-y lg:border-t dark:divide-zinc-800 dark:border-zinc-800">
            {orders.map((order) => (
              <OrderRow key={order.orderId} order={order} onOpen={openDetail} onStatusSettled={notifyStatusSettled} />
            ))}
          </tbody>
        </table>
      </div>
      <OrderDetailDialog ref={dialogRef} />
      {/* 알림 영역은 항상 두고 문구만 바꿔야 화면 낭독기가 읽는다 */}
      <div role="status" className="pointer-events-none fixed inset-x-0 bottom-6 z-10 flex justify-center px-4">
        {notice && (
          <p
            className={`rounded-md px-4 py-2 text-sm shadow-lg ${
              notice.tone === "error"
                ? "bg-red-600 text-white"
                : "bg-zinc-900 text-white dark:bg-zinc-100 dark:text-zinc-900"
            }`}
          >
            {notice.text}
          </p>
        )}
      </div>
    </>
  );
}
