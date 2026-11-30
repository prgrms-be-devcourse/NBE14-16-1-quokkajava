import type {
  AdminProduct,
  CustomerProduct,
  ProductCreateRequest,
  ProductModifyRequest,
} from "@/types/product";
import { apiGet, apiPatch, apiPost, apiPut } from "./client";

// ── 고객 ──────────────────────────────────────────

// 판매 중인 상품 목록
export function getProducts() {
  return apiGet<CustomerProduct[]>("/api/products");
}

// 판매 중인 상품 단건
export function getProduct(id: number) {
  return apiGet<CustomerProduct>(`/api/products/${id}`);
}

// ── 관리자 ────────────────────────────────────────

// 전체 목록, onSale을 주면 판매중/판매중지만
export function getAdminProducts(onSale?: boolean) {
  const query = onSale === undefined ? "" : `?onSale=${onSale}`;
  return apiGet<AdminProduct[]>(`/api/admin/products${query}`);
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
