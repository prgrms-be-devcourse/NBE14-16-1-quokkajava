// 백엔드 OrderStatus enum과 같은 값
export type OrderStatus = "ORDERED" | "PREPARING" | "SHIPPING" | "DELIVERED" | "CANCELED";

// 화면에 보여 줄 한글 이름 (고객·관리자 화면 공용)
export const ORDER_STATUS_LABEL: Record<OrderStatus, string> = {
  ORDERED: "주문 접수",
  PREPARING: "상품 준비 중",
  SHIPPING: "배송 중",
  DELIVERED: "배송 완료",
  CANCELED: "주문 취소",
};

// 백엔드 OrderItemResponse
export type OrderItem = {
  orderItemId: number;
  productId: number;
  productName: string;
  quantity: number;
  unitPrice: number; // 주문 당시 가격
};

// 백엔드 OrderResponse
export type Order = {
  orderId: number;
  merged?: boolean; // 주문 생성(POST) 응답에만 있음
  email: string;
  address: string;
  zipcode: string;
  status: OrderStatus;
  deliveryDate: string; // "2026-12-01"
  totalPrice: number;
  items: OrderItem[];
  createdAt: string;
  updatedAt: string;
};

// 백엔드 OrderCreateRequest (POST /api/orders 요청)
export type OrderCreateRequest = {
  email: string;
  address: string;
  zipcode: string;
  items: { productId: number; quantity: number }[];
};