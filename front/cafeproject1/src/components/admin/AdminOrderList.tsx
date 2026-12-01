"use client";

import { useRef } from "react";
import type { Order } from "@/types/order";
import OrderDetailDialog, { type OrderDetailDialogHandle } from "./OrderDetailDialog";
import OrderRow from "./OrderRow";

// 주문 표와 상세 모달 하나. 모달은 표 바깥에 둬서 표 안에 표가 중첩되지 않게 한다
export default function AdminOrderList({ orders }: { orders: Order[] }) {
  const dialogRef = useRef<OrderDetailDialogHandle>(null);
  const openDetail = (orderId: number) => dialogRef.current?.open(orderId);

  return (
    <>
      <table>
        <thead>
          <tr>
            <th>주문번호</th>
            <th>이메일</th>
            <th>주소</th>
            <th>우편번호</th>
            <th>배송일</th>
            <th>상태</th>
            <th>상품</th>
            <th>총액</th>
            <th>주문시각</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((order) => (
            <OrderRow key={order.orderId} order={order} onOpen={openDetail} />
          ))}
        </tbody>
      </table>
      <OrderDetailDialog ref={dialogRef} />
    </>
  );
}
