import { formatPrice } from "@/lib/format";
import type { Order } from "@/types/order";

// 주문 상품 목록 + 총 결제 금액 (주문 상세·주문 완료 화면 공용)
export default function OrderItemList({ order }: { order: Order }) {
  return (
    <section className="flex flex-col gap-3">
      <h2 className="text-lg font-semibold">주문 상품</h2>
      <ul className="divide-y divide-zinc-200 border-y border-zinc-200 dark:divide-zinc-800 dark:border-zinc-800">
        {order.items.map((item) => (
          <li key={item.orderItemId} className="flex items-center justify-between gap-4 py-3 text-sm">
            <div className="flex flex-col">
              <span className="font-medium">{item.productName}</span>
              <span className="text-zinc-500">
                {formatPrice(item.unitPrice)} × {item.quantity}
              </span>
            </div>
            <span className="shrink-0 font-medium">{formatPrice(item.unitPrice * item.quantity)}</span>
          </li>
        ))}
      </ul>
      <div className="flex items-center justify-between">
        <span className="font-medium">총 결제 금액</span>
        <span className="text-xl font-semibold">{formatPrice(order.totalPrice)}</span>
      </div>
    </section>
  );
}