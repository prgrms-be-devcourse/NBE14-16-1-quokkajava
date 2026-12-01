import type {
  AdminProduct,
  CustomerProduct,
  ProductCreateRequest,
  ProductModifyRequest,
} from "@/types/product";
import type { PageResponse } from "@/types/page";
import { apiGet, apiPatch, apiPost, apiPut } from "./client";

// ── 고객 ──────────────────────────────────────────

// 판매 중인 상품 목록 (페이지 단위, page는 0부터, 최신 등록순)
export const CUSTOMER_PAGE_SIZE = 12;

export function getProducts(page = 0, size = CUSTOMER_PAGE_SIZE) {
  return apiGet<PageResponse<CustomerProduct>>(`/api/products?page=${page}&size=${size}`);
}

// 판매 중인 상품 단건
export function getProduct(id: number) {
  return apiGet<CustomerProduct>(`/api/products/${id}`);
}

// ── 관리자 ────────────────────────────────────────

// 전체 목록 (페이지 단위, page는 0부터, 최신 등록순), onSale을 주면 판매중/판매중지만
export const ADMIN_PAGE_SIZE = 20;

export function getAdminProducts({ onSale, page = 0, size = ADMIN_PAGE_SIZE }: { onSale?: boolean; page?: number; size?: number } = {}) {
  const query = new URLSearchParams({ page: String(page), size: String(size) });
  if (onSale !== undefined) query.set("onSale", String(onSale));
  return apiGet<PageResponse<AdminProduct>>(`/api/admin/products?${query}`);
}

export function getAdminProduct(id: number) {
  return apiGet<AdminProduct>(`/api/admin/products/${id}`);
}

export function createProduct(body: ProductCreateRequest) {
  return apiPost<AdminProduct>("/api/admin/products", body);
}

// 보낸 필드만 수정된다
export function modifyProduct(id: number, body: ProductModifyRequest) {
  return apiPut<AdminProduct>(`/api/admin/products/${id}`, body);
}

export function changeOnSale(id: number, onSale: boolean) {
  return apiPatch<undefined>(`/api/admin/products/${id}`, { onSale });
}

// 삭제는 실제로 지우지 않고 판매중지로 처리한다 (팀 결정, DELETE API는 쓰지 않음)
export function deleteProduct(id: number) {
  return changeOnSale(id, false);
}
