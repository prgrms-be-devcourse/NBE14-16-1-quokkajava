import { apiGet, apiPatch } from "@/lib/api/client";
import type { Order, OrderStatus } from "@/types/order";
import type { PageDto } from "@/types/page";
import type { RsData } from "@/types/rsData";

// 관리자가 고를 수 있는 페이지당 주문 수
export const PAGE_SIZES = [20, 50, 80, 100] as const;
export const DEFAULT_PAGE_SIZE = 20;

// 검색 기준. 한 번에 하나로만 찾는다 (부분 일치, 대소문자 무시)
export const SEARCH_TYPE_LABEL = {
  EMAIL: "이메일",
  PRODUCT_NAME: "상품명",
  ZIPCODE: "우편번호",
} as const;
export type AdminOrderSearchType = keyof typeof SEARCH_TYPE_LABEL;

// 목록 필터. 값이 없으면 전체
export type AdminOrderFilter = {
  status?: OrderStatus;
  deliveryDate?: string; // "2026-12-01"
  searchType?: AdminOrderSearchType;
  keyword?: string;
};

// 관리자 주문 API도 GET이 RsData로 감싸서 온다 (order.ts와 같음)
// page는 0부터 시작, size는 1~100 (범위 밖이면 400)
export async function getAdminOrders(filter: AdminOrderFilter, page: number, size: number): Promise<PageDto<Order>> {
  const query = new URLSearchParams({ page: String(page), size: String(size) });
  if (filter.status) query.set("status", filter.status);
  if (filter.deliveryDate) query.set("deliveryDate", filter.deliveryDate);
  // keyword만 보내면 백엔드가 400이라 둘 다 있을 때만 보낸다
  if (filter.searchType && filter.keyword) {
    query.set("searchType", filter.searchType);
    query.set("keyword", filter.keyword);
  }
  const rs = await apiGet<RsData<PageDto<Order>>>(`/api/admin/orders?${query}`);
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
