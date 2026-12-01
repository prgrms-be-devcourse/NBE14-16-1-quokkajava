"use client";

import Link from "next/link";
import { usePathname, useSearchParams } from "next/navigation";
import { useRef } from "react";
import type { Order } from "@/types/order";
import OrderDetailDialog, { type OrderDetailDialogHandle } from "./OrderDetailDialog";
import OrderRow from "./OrderRow";

const COLUMNS = ["주문번호", "이메일", "주소", "우편번호", "상태", "상품", "총액", "주문시각"];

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

  // 다른 조건(상태, 크기)은 두고 배송일만 건 주소
  function dateHref(deliveryDate: string): string {
    const query = new URLSearchParams(searchParams);
    query.set("deliveryDate", deliveryDate);
    query.delete("page");
    return `${pathname}?${query}`;
  }

  return (
    <>
      <table>
        <thead>
          <tr>
            {COLUMNS.map((c) => (
              <th key={c}>{c}</th>
            ))}
          </tr>
        </thead>
        {groupByDeliveryDate(orders).map((group) => (
          // 배송일 그룹마다 tbody를 하나씩 둔다 (표 하나에 tbody 여러 개는 유효한 HTML)
          <tbody key={`${group.deliveryDate}-${group.orders[0].orderId}`}>
            <tr>
              <th colSpan={COLUMNS.length} scope="rowgroup">
                {group.deliveryDate} 배송 · 이 페이지 {group.orders.length}건
                {filteredDate !== group.deliveryDate && (
                  <>
                    {" "}
                    <Link href={dateHref(group.deliveryDate)}>이 날짜만 보기</Link>
                  </>
                )}
              </th>
            </tr>
            {group.orders.map((order) => (
              <OrderRow key={order.orderId} order={order} onOpen={openDetail} />
            ))}
          </tbody>
        ))}
      </table>
      <OrderDetailDialog ref={dialogRef} />
    </>
  );
}
