import { apiGet, apiPatch } from "@/lib/api/client";
import type { Order, OrderStatus } from "@/types/order";
import type { RsData } from "@/types/rsData";

// 관리자 주문 목록은 페이지 단위로 온다 (#106)
export type AdminOrderPage = {
  content: Order[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};

// 관리자가 고를 수 있는 페이지당 주문 수
export const PAGE_SIZES = [20, 50, 80, 100] as const;
export const DEFAULT_PAGE_SIZE = 20;

// 목록 필터. 값이 없으면 전체
export type AdminOrderFilter = {
  status?: OrderStatus;
  deliveryDate?: string; // "2026-12-01"
};

// 관리자 주문 API도 GET이 RsData로 감싸서 온다 (order.ts와 같음)
// page는 0부터 시작, size는 1~100 (범위 밖이면 400)
export async function getAdminOrders(filter: AdminOrderFilter, page: number, size: number): Promise<AdminOrderPage> {
  const query = new URLSearchParams({ page: String(page), size: String(size) });
  if (filter.status) query.set("status", filter.status);
  if (filter.deliveryDate) query.set("deliveryDate", filter.deliveryDate);
  const rs = await apiGet<RsData<AdminOrderPage>>(`/api/admin/orders?${query}`);
  return rs.data!;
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
