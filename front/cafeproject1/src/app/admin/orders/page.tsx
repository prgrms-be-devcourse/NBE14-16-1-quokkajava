import { Suspense } from "react";
import AdminOrderTable, { AdminOrderTableSkeleton } from "@/components/admin/AdminOrderTable";

export default function AdminOrdersPage({ searchParams }: PageProps<"/admin/orders">) {
  return (
    <section>
      <h1>주문 관리</h1>
      <Suspense fallback={<AdminOrderTableSkeleton />}>
        <AdminOrderTable searchParams={searchParams} />
      </Suspense>
    </section>
  );
}
