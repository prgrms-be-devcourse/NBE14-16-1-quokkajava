import { ApiError } from "@/lib/api/client";
import { getAdminOrders } from "@/lib/api/adminOrder";
import { formatDateTime, formatPrice } from "@/lib/format";
import type { Order, OrderItem } from "@/types/order";
import OrderStatusSelect from "./OrderStatusSelect";

// 예: "에티오피아 예가체프 ×2 외 1건"
function summarizeItems(items: OrderItem[]): string {
  if (items.length === 0) return "-";
  const [first, ...rest] = items;
  const head = `${first.productName} ×${first.quantity}`;
  return rest.length > 0 ? `${head} 외 ${rest.length}건` : head;
}

export default async function AdminOrderTable() {
  let orders: Order[] | null = null;
  let error: string | null = null;
  try {
    orders = await getAdminOrders();
  } catch (e) {
    error = e instanceof ApiError ? e.message : "주문 목록을 불러오지 못했습니다.";
  }

  if (error) return <p role="alert">{error}</p>;
  if (!orders || orders.length === 0) return <p>주문이 없습니다.</p>;

  return (
    <table>
      <thead>
        <tr>
          <th>주문번호</th>
          <th>이메일</th>
          <th>주소</th>
          <th>우편번호</th>
          <th>배송일</th>
          <th>상태</th>
          <th>상품</th>
          <th>총액</th>
          <th>주문시각</th>
        </tr>
      </thead>
      <tbody>
        {orders.map((order) => (
          <tr key={order.orderId}>
            <td>{order.orderId}</td>
            <td>{order.email}</td>
            <td>{order.address}</td>
            <td>{order.zipcode}</td>
            <td>{order.deliveryDate}</td>
            <td>
              <OrderStatusSelect orderId={order.orderId} status={order.status} />
            </td>
            <td>{summarizeItems(order.items)}</td>
            <td>{formatPrice(order.totalPrice)}</td>
            <td>{formatDateTime(order.createdAt)}</td>
          </tr>
        ))}
      </tbody>
    </table>
  );
}

export function AdminOrderTableSkeleton() {
  return <p>불러오는 중...</p>;
}
