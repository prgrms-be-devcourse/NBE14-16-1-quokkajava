// 백엔드 RsData, OrderResponse, OrderItemResponse, OrderStatus와 같은 모양

export type RsData<T> = {
  statusCode: number;
  code: string;
  message: string;
  data: T;
};

export type OrderStatus =
  | "ORDERED"
  | "PREPARING"
  | "SHIPPING"
  | "DELIVERED"
  | "CANCELED";

export const ORDER_STATUS_LABEL: Record<OrderStatus, string> = {
  ORDERED: "주문 접수",
  PREPARING: "상품 준비 중",
  SHIPPING: "배송 중",
  DELIVERED: "배송 완료",
  CANCELED: "취소",
};

export type OrderItemResponse = {
  orderItemId: number;
  productId: number;
  productName: string;
  quantity: number;
  unitPrice: number;
};

export type OrderResponse = {
  orderId: number;
  email: string;
  address: string;
  zipcode: string;
  status: OrderStatus;
  deliveryDate: string; // LocalDate: "2026-11-30"
  totalPrice: number;
  items: OrderItemResponse[];
  createdAt: string; // LocalDateTime: "2026-11-30T10:20:30.123"
  updatedAt: string;
};
