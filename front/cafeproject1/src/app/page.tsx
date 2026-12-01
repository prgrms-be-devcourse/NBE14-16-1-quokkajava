import { Suspense } from "react";
import ProductList, { ProductListSkeleton } from "@/components/product/ProductList";

export default function Home({ searchParams }: PageProps<"/">) {
  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">상품 목록</h1>
      <Suspense fallback={<ProductListSkeleton />}>
        <ProductList searchParams={searchParams} />
      </Suspense>
    </section>
  );
}
