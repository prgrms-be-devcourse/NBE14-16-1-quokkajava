import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import { ApiError } from "@/lib/api/client";
import { getOrder } from "@/lib/api/order";
import { formatDateTime, formatDeliveryDate } from "@/lib/format";
import { ORDER_STATUS_LABEL, type Order } from "@/types/order";
import OrderItemList from "@/components/order/OrderItemList";

export default function OrderDetailPage({ params }: PageProps<"/orders/[id]">) {
  return (
    <section className="flex flex-col gap-6">
      <Link href="/orders" className="text-sm text-zinc-500 hover:underline">
        ← 내 주문
      </Link>
      <Suspense fallback={<OrderDetailSkeleton />}>
        <OrderDetail params={params} />
      </Suspense>
    </section>
  );
}

async function OrderDetail({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  if (!/^\d+$/.test(id)) notFound(); // /orders/abc 같은 주소는 바로 "찾을 수 없음"

  let order: Order;
  try {
    order = await getOrder(Number(id));
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) notFound(); // 백엔드 ORDER_NOT_FOUND(101)
    return (
      <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
        {e instanceof ApiError ? e.message : "주문을 불러오지 못했습니다."}
      </p>
    );
  }

  return (
    <article className="flex flex-col gap-6">
      <header className="flex flex-wrap items-center justify-between gap-2">
        <h1 className="text-2xl font-semibold">주문 번호 {order.orderId}</h1>
        <span className="rounded-full bg-zinc-100 px-3 py-1 text-sm dark:bg-zinc-800">
          {ORDER_STATUS_LABEL[order.status]}
        </span>
      </header>

      <dl className="grid grid-cols-[5rem_1fr] gap-x-4 gap-y-2 rounded-lg border border-zinc-200 p-4 text-sm dark:border-zinc-800">
        <dt className="text-zinc-500">주문 일시</dt>
        <dd>{formatDateTime(order.createdAt)}</dd>
        <dt className="text-zinc-500">배송</dt>
        <dd>{formatDeliveryDate(order.deliveryDate)}</dd>
        <dt className="text-zinc-500">이메일</dt>
        <dd className="break-all">{order.email}</dd>
        <dt className="text-zinc-500">배송지</dt>
        <dd>
          ({order.zipcode}) {order.address}
        </dd>
      </dl>
      <OrderItemList order={order} />
    </article>
  );
}

function OrderDetailSkeleton() {
  return (
    <div aria-busy="true" className="space-y-4">
      <div className="h-8 w-1/3 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
      <div className="h-32 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
      <div className="h-24 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
    </div>
  );
}