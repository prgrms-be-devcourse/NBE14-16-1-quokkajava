"use client";

import { useEffect, useState } from "react";
import { ORDER_STATUS_LABEL, type OrderResponse, type RsData } from "./types";

const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

export default function AdminOrdersPage() {
  const [orders, setOrders] = useState<OrderResponse[] | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch(`${API_BASE_URL}/api/admin/orders`)
      .then(async (res) => {
        const body: RsData<OrderResponse[]> = await res.json();
        if (!res.ok) throw new Error(body.message);
        setOrders(body.data);
      })
      .catch((e: Error) => setError(e.message));
  }, []);

  return (
    <main>
      <h1>주문 관리</h1>
      {error ? (
        <p>주문 목록을 불러오지 못했습니다: {error}</p>
      ) : orders === null ? (
        <p>불러오는 중...</p>
      ) : orders.length === 0 ? (
        <p>주문이 없습니다.</p>
      ) : (
        <table>
          <thead>
            <tr>
              <th>주문번호</th>
              <th>이메일</th>
              <th>주소</th>
              <th>우편번호</th>
              <th>배송일</th>
              <th>상태</th>
              <th>총액</th>
              <th>주문시각</th>
            </tr>
          </thead>
          <tbody>
            {orders.map((order) => (
              <tr key={order.orderId}>
                <td>{order.orderId}</td>
                <td>{order.email}</td>
                <td>{order.address}</td>
                <td>{order.zipcode}</td>
                <td>{order.deliveryDate}</td>
                <td>{ORDER_STATUS_LABEL[order.status]}</td>
                <td>{order.totalPrice.toLocaleString("ko-KR")}원</td>
                <td>{order.createdAt.slice(0, 16).replace("T", " ")}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </main>
  );
}
