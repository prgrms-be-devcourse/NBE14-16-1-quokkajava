import { ApiError } from "@/lib/api/client";
import { getAdminOrders } from "@/lib/api/adminOrder";
import type { Order } from "@/types/order";
import AdminOrderList from "./AdminOrderList";

export default async function AdminOrderTable() {
  let orders: Order[] | null = null;
  let error: string | null = null;
  try {
    orders = await getAdminOrders();
  } catch (e) {
    error = e instanceof ApiError ? e.message : "주문 목록을 불러오지 못했습니다.";
  }

  if (error) return <p role="alert">{error}</p>;
  if (!orders || orders.length === 0) return <p>주문이 없습니다.</p>;

  return <AdminOrderList orders={orders} />;
}

export function AdminOrderTableSkeleton() {
  return <p>불러오는 중...</p>;
}
