import Link from "next/link";
import { Suspense } from "react";
import AdminProductTable, { AdminProductTableSkeleton } from "@/components/admin/AdminProductTable";

export default function AdminProductsPage({ searchParams }: PageProps<"/admin/products">) {
  return (
    <section className="flex flex-col gap-6">
      <div className="flex items-center justify-between">
        <h1 className="text-2xl font-semibold">상품 관리</h1>
        <Link
          href="/admin/products/new"
          className="rounded-md bg-zinc-900 px-4 py-2 text-sm text-white hover:bg-zinc-700 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
        >
          상품 등록
        </Link>
      </div>
      <Suspense fallback={<AdminProductTableSkeleton />}>
        <AdminProductTable searchParams={searchParams} />
      </Suspense>
    </section>
  );
}
