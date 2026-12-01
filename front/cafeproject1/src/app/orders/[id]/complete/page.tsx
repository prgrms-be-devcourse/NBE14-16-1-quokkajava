import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import OrderItemList from "@/components/order/OrderItemList";
import { ApiError } from "@/lib/api/client";
import { getOrder } from "@/lib/api/order";
import { formatDeliveryDate } from "@/lib/format";
import type { Order } from "@/types/order";

// 주문서(#11)가 주문 성공 후 /orders/{id}/complete?merged=true|false 로 보낸다 (#193)
export default function OrderCompletePage({ params, searchParams }: PageProps<"/orders/[id]/complete">) {
  return (
    <section className="mx-auto flex w-full max-w-xl flex-col gap-6">
      <Suspense fallback={<OrderCompleteSkeleton />}>
        <OrderComplete params={params} searchParams={searchParams} />
      </Suspense>
    </section>
  );
}

async function OrderComplete({
  params,
  searchParams,
}: {
  params: Promise<{ id: string }>;
  searchParams: Promise<Record<string, string | string[] | undefined>>;
}) {
  const { id } = await params;
  if (!/^\d+$/.test(id)) notFound();

  // 주소에 붙은 값은 문자열이라 "true"와 비교해야 한다 ("false"도 문자열이라 그냥 쓰면 참이 됨)
  const merged = (await searchParams).merged === "true";

  let order: Order;
  try {
    order = await getOrder(Number(id));
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) notFound();
    return (
      <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
        {e instanceof ApiError ? e.message : "주문을 불러오지 못했습니다."}
      </p>
    );
  }

  return (
    <>
      <header className="flex flex-col items-center gap-2 py-6 text-center">
        <h1 className="text-2xl font-semibold">
          {merged ? "기존 주문에 상품을 추가했어요" : "주문이 완료되었습니다"}
        </h1>
        <p className="text-sm text-zinc-500">
          주문 번호 {order.orderId} · {formatDeliveryDate(order.deliveryDate)}
        </p>
      </header>

      {merged && (
        <p className="rounded-md bg-zinc-100 p-4 text-sm text-zinc-700 dark:bg-zinc-900 dark:text-zinc-300">
          오늘 같은 배송지로 주문하신 내역이 있어서 하나로 합쳤어요. 아래는 합쳐진 전체 주문이에요.
        </p>
      )}

      <OrderItemList order={order} />

      <div className="flex gap-3">
        <Link
          href={`/orders/${order.orderId}`}
          className="flex-1 rounded-md border border-zinc-300 py-3 text-center text-sm font-medium hover:bg-zinc-50 dark:border-zinc-700 dark:hover:bg-zinc-900"
        >
          주문 상세 보기
        </Link>
        <Link
          href="/"
          className="flex-1 rounded-md bg-zinc-900 py-3 text-center text-sm font-medium text-white hover:bg-zinc-700 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
        >
          쇼핑 계속하기
        </Link>
      </div>
    </>
  );
}

function OrderCompleteSkeleton() {
  return (
    <div aria-busy="true" className="space-y-4">
      <div className="mx-auto h-8 w-2/3 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
      <div className="h-32 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
    </div>
  );
}