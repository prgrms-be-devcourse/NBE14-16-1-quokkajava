// 고객용 상품 (CustomerProductDTO) — GET /api/products
export type CustomerProduct = {
  id: number;
  name: string;
  origin: string | null;
  description: string | null;
  imageUrl: string | null;
  price: number;
};

// 관리자용 상품 (AdminProductResponse) — /api/admin/products
export type AdminProduct = CustomerProduct & {
  onSale: boolean;
  createDate: string; // LocalDateTime, 예: "2026-11-30T12:34:56.789"
  modifyDate: string;
};

// 등록 요청 (ProductRequestDTO)
// name, price 필수 / origin·description 255자 이하 / imageUrl은 http(s) URL / onSale 생략 시 true
export type ProductCreateRequest = {
  name: string;
  price: number;
  origin?: string;
  description?: string;
  imageUrl?: string;
  onSale?: boolean;
};

// 수정 요청 (ProductModifyRequestDTO) — 보낸 필드만 바뀌고, 안 보낸 필드는 기존 값 유지
export type ProductModifyRequest = Partial<ProductCreateRequest>;
