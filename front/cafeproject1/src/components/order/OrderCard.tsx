import Link from "next/link";
import { formatPrice } from "@/lib/format";
import { ORDER_STATUS_LABEL, type Order } from "@/types/order";

// 주문 한 건 카드 (누르면 주문 상세로 이동)
export default function OrderCard({ order }: { order: Order }) {
  return (
    <Link
      href={`/orders/${order.orderId}`}
      className="block rounded-lg border border-zinc-200 p-4 transition hover:bg-zinc-50 dark:border-zinc-800 dark:hover:bg-zinc-900"
    >
      <div className="flex items-center justify-between">
        <span className="text-sm text-zinc-500">주문 번호 {order.orderId}</span>
        <span className="rounded-full bg-zinc-100 px-2 py-0.5 text-xs dark:bg-zinc-800">
          {ORDER_STATUS_LABEL[order.status]}
        </span>
      </div>

      <ul className="mt-3 space-y-1 text-sm">
        {order.items.map((item) => (
          <li key={item.orderItemId} className="flex justify-between gap-4">
            <span>
              {item.productName} × {item.quantity}
            </span>
            <span className="shrink-0 text-zinc-500">{formatPrice(item.unitPrice * item.quantity)}</span>
          </li>
        ))}
      </ul>

      <div className="mt-3 flex items-center justify-between gap-4 border-t border-zinc-200 pt-3 dark:border-zinc-800">
        <span className="truncate text-sm text-zinc-500">{order.address}</span>
        <span className="shrink-0 font-semibold">{formatPrice(order.totalPrice)}</span>
      </div>
    </Link>
  );
}