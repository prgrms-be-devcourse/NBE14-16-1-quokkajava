"use client";

import { useState, type SyntheticEvent } from "react";
import { ApiError } from "@/lib/api/client";
import { getMyOrders } from "@/lib/api/order";
import type { Order } from "@/types/order";
import OrderCard from "./OrderCard";

export default function MyOrders() {
  const [email, setEmail] = useState("");
  const [orders, setOrders] = useState<Order[] | null>(null); // null = 아직 조회 전
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState<string | null>(null);

  async function handleSubmit(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault(); // 폼 제출 시 페이지 새로고침 막기
    setLoading(true);
    setError(null);
    try {
      setOrders(await getMyOrders(email.trim()));
    } catch (err) {
      setOrders(null);
      setError(err instanceof ApiError ? err.message : "주문을 불러오지 못했습니다.");
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex flex-col gap-6">
      <form onSubmit={handleSubmit} className="flex gap-2">
        <input
          type="email"
          required
          value={email}
          onChange={(e) => setEmail(e.target.value)}
          placeholder="주문할 때 입력한 이메일"
          aria-label="이메일"
          className="flex-1 rounded-md border border-zinc-300 bg-transparent px-3 py-2 text-sm dark:border-zinc-700"
        />
        <button
          type="submit"
          disabled={loading}
          className="rounded-md bg-zinc-900 px-4 py-2 text-sm font-medium text-white hover:bg-zinc-700 disabled:opacity-50 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
        >
          {loading ? "조회 중..." : "조회"}
        </button>
      </form>

      {error && (
        <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
          {error}
        </p>
      )}

      {orders && orders.length === 0 && (
        <p className="py-16 text-center text-zinc-500">주문 내역이 없습니다.</p>
      )}

     {orders && orders.length > 0 && (
        <div className="flex flex-col gap-8">
          {groupByDeliveryDate(orders).map(([date, group]) => (
            <section key={date} className="flex flex-col gap-3">
              <h2 className="text-lg font-semibold">{formatDeliveryDate(date)}</h2>
              <ul className="flex flex-col gap-3">
                {group.map((order) => (
                  <li key={order.orderId}>
                    <OrderCard order={order} />
                  </li>
                ))}
              </ul>
            </section>
          ))}
        </div>
      )}
    </div>
  );
}
 
// 배송일별로 묶기 (백엔드가 배송일 최신순으로 주니까 순서는 그대로 유지)
function groupByDeliveryDate(orders: Order[]): [string, Order[]][] {
  const groups = new Map<string, Order[]>();
  for (const order of orders) {
    const list = groups.get(order.deliveryDate) ?? [];
    list.push(order);
    groups.set(order.deliveryDate, list);
  }
  return [...groups.entries()];
}

// "2026-12-01" → "12월 1일 배송 시작"
function formatDeliveryDate(date: string): string {
  const [, month, day] = date.split("-");
  return `${Number(month)}월 ${Number(day)}일 배송 시작`;
}