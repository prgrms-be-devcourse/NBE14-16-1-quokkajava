"use client";

import Link from "next/link";
import { usePathname, useSearchParams } from "next/navigation";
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

type DeliveryGroup = { deliveryDate: string; orders: Order[] };

// 목록은 주문시각 내림차순이고 배송일은 주문시각으로 정해지므로(14시 마감),
// 같은 배송일의 주문은 이어서 온다. 배송일이 바뀌는 곳에서 그룹을 나눈다
function groupByDeliveryDate(orders: Order[]): DeliveryGroup[] {
  const groups: DeliveryGroup[] = [];
  for (const order of orders) {
    const last = groups.at(-1);
    if (last && last.deliveryDate === order.deliveryDate) last.orders.push(order);
    else groups.push({ deliveryDate: order.deliveryDate, orders: [order] });
  }
  return groups;
}

// 주문 표와 상세 모달 하나. 모달은 표 바깥에 둬서 표 안에 표가 중첩되지 않게 한다
export default function AdminOrderList({ orders }: { orders: Order[] }) {
  const dialogRef = useRef<OrderDetailDialogHandle>(null);
  const openDetail = (orderId: number) => dialogRef.current?.open(orderId);
  const pathname = usePathname();
  const searchParams = useSearchParams();
  const filteredDate = searchParams.get("deliveryDate");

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

  // 다른 조건(상태, 크기)은 두고 배송일만 건 주소
  function dateHref(deliveryDate: string): string {
    const query = new URLSearchParams(searchParams);
    query.set("deliveryDate", deliveryDate);
    query.delete("page");
    return `${pathname}?${query}`;
  }

  return (
    <>
      <div className="overflow-x-auto rounded-lg border border-zinc-200 dark:border-zinc-800">
        <table className="w-full min-w-[960px] text-left text-sm">
          <thead className="whitespace-nowrap bg-zinc-50 text-xs text-zinc-500 dark:bg-zinc-900">
            <tr>
              {COLUMNS.map((c) => (
                <th key={c.label} className={`px-4 py-3 font-medium ${c.className ?? ""}`}>
                  {c.label}
                </th>
              ))}
            </tr>
          </thead>
          {groupByDeliveryDate(orders).map((group) => (
            // 배송일 그룹마다 tbody를 하나씩 둔다 (표 하나에 tbody 여러 개는 유효한 HTML)
            <tbody
              key={`${group.deliveryDate}-${group.orders[0].orderId}`}
              className="divide-y divide-zinc-200 border-t border-zinc-200 dark:divide-zinc-800 dark:border-zinc-800"
            >
              <tr className="bg-zinc-50/60 dark:bg-zinc-900/60">
                <th colSpan={COLUMNS.length} scope="rowgroup" className="px-4 py-2 font-medium">
                  <span className="tabular-nums">{group.deliveryDate}</span> 배송
                  <span className="ml-2 text-xs font-normal text-zinc-500">이 페이지 {group.orders.length}건</span>
                  {filteredDate !== group.deliveryDate && (
                    <Link
                      href={dateHref(group.deliveryDate)}
                      className="ml-3 text-xs font-normal text-zinc-500 underline hover:text-foreground"
                    >
                      이 날짜만 보기
                    </Link>
                  )}
                </th>
              </tr>
              {group.orders.map((order) => (
                <OrderRow key={order.orderId} order={order} onOpen={openDetail} onStatusChanged={notifyStatusChanged} />
              ))}
            </tbody>
          ))}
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
