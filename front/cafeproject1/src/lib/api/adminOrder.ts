import { apiGet } from "@/lib/api/client";
import type { Order } from "@/types/order";
import type { RsData } from "@/types/rsData";

// 관리자 주문 API도 GET이 RsData로 감싸서 온다 (order.ts와 같음)
export async function getAdminOrders(): Promise<Order[]> {
  const rs = await apiGet<RsData<Order[]>>("/api/admin/orders");
  return rs.data ?? [];
}
