import { apiGet, apiPost } from "@/lib/api/client";
import type { Order, OrderCreateRequest } from "@/types/order";
import type { RsData } from "@/types/rsData";

// 주문 API는 GET도 RsData로 감싸서 온다 (상품 API와 다름)
export async function getMyOrders(email: string): Promise<Order[]> {
  const rs = await apiGet<RsData<Order[]>>(`/api/orders?email=${encodeURIComponent(email)}`);
  return rs.data ?? [];
}

export async function getOrder(id: number): Promise<Order> {
  const rs = await apiGet<RsData<Order>>(`/api/orders/${id}`);
  return rs.data!;
}

// 새 주문이면 201, 기존 주문에 합쳐지면 200 (merged: true)
export async function createOrder(request: OrderCreateRequest): Promise<Order> {
  const rs = await apiPost<Order>("/api/orders", request);
  return rs.data!;
}