import { notFound } from "next/navigation";
import { Suspense } from "react";
import ProductForm from "@/components/admin/ProductForm";
import { ApiError } from "@/lib/api/client";
import { getAdminProduct } from "@/lib/api/product";
import type { AdminProduct } from "@/types/product";

export default function EditProductPage({ params }: PageProps<"/admin/products/[id]/edit">) {
  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">상품 수정</h1>
      <Suspense fallback={<div aria-busy="true" className="h-96 max-w-xl animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />}>
        <EditProduct params={params} />
      </Suspense>
    </section>
  );
}

async function EditProduct({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  if (!/^\d+$/.test(id)) notFound();

  let product: AdminProduct;
  try {
    product = await getAdminProduct(Number(id));
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) notFound();
    return (
      <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
        {e instanceof ApiError ? e.message : "상품을 불러오지 못했습니다."}
      </p>
    );
  }

  return (
    <>
      <p className="-mt-4 text-sm text-zinc-500">
        {product.id}번 상품 · {product.onSale ? "판매중" : "판매중지"}
      </p>
      <ProductForm product={product} />
    </>
  );
}
