import { Suspense } from "react";
import AdminOrderTable, { AdminOrderTableSkeleton } from "@/components/admin/AdminOrderTable";

export default function AdminOrdersPage({ searchParams }: PageProps<"/admin/orders">) {
  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">주문 관리</h1>
      <Suspense fallback={<AdminOrderTableSkeleton />}>
        <AdminOrderTable searchParams={searchParams} />
      </Suspense>
    </section>
  );
}
