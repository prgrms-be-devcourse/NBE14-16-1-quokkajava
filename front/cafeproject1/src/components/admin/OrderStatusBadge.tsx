import { ORDER_STATUS_LABEL, type OrderStatus } from "@/types/order";

// 상태별 색. 배지와 상태 select가 같이 쓴다
export const ORDER_STATUS_TONE: Record<OrderStatus, string> = {
  ORDERED: "bg-blue-100 text-blue-700 dark:bg-blue-950 dark:text-blue-300",
  PREPARING: "bg-amber-100 text-amber-800 dark:bg-amber-950 dark:text-amber-300",
  SHIPPING: "bg-violet-100 text-violet-700 dark:bg-violet-950 dark:text-violet-300",
  DELIVERED: "bg-green-100 text-green-700 dark:bg-green-950 dark:text-green-300",
  CANCELED: "bg-zinc-100 text-zinc-500 dark:bg-zinc-900",
};

export default function OrderStatusBadge({ status }: { status: OrderStatus }) {
  return (
    <span className={`whitespace-nowrap rounded-full px-2 py-0.5 text-xs ${ORDER_STATUS_TONE[status]}`}>
      {ORDER_STATUS_LABEL[status]}
    </span>
  );
}
