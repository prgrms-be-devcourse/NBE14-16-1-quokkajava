import { apiGet, apiPatch } from "@/lib/api/client";
import type { Order, OrderStatus } from "@/types/order";
import type { RsData } from "@/types/rsData";

// 관리자 주문 목록은 페이지 단위로 온다 (#106)
type AdminOrderPage = {
  content: Order[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

// 관리자 주문 API도 GET이 RsData로 감싸서 온다 (order.ts와 같음)
export async function getAdminOrders(): Promise<Order[]> {
  const rs = await apiGet<RsData<AdminOrderPage>>("/api/admin/orders");
  return rs.data?.content ?? [];
}

// 없는 주문은 404 ORDER_NOT_FOUND
export async function getAdminOrder(id: number): Promise<Order> {
  const rs = await apiGet<RsData<Order>>(`/api/admin/orders/${id}`);
  return rs.data!;
}

// 허용되지 않는 전이는 409 INVALID_STATUS_TRANSITION
export async function changeOrderStatus(id: number, status: OrderStatus): Promise<Order> {
  const rs = await apiPatch<Order>(`/api/admin/orders/${id}`, { status });
  return rs.data!;
}
