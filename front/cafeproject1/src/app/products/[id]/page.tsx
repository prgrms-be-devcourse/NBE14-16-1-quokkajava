import Link from "next/link";
import { notFound } from "next/navigation";
import { Suspense } from "react";
import AddToCart from "@/components/product/AddToCart";
import ProductImage from "@/components/product/ProductImage";
import { ApiError } from "@/lib/api/client";
import { getProduct } from "@/lib/api/product";
import { formatPrice } from "@/lib/format";
import type { CustomerProduct } from "@/types/product";

export default function ProductDetailPage({ params }: PageProps<"/products/[id]">) {
  return (
    <section className="flex flex-col gap-6">
      <Link href="/" className="text-sm text-zinc-500 hover:underline">
        ← 상품 목록
      </Link>
      <Suspense fallback={<ProductDetailSkeleton />}>
        <ProductDetail params={params} />
      </Suspense>
    </section>
  );
}

// 판매 중인 상품만 보인다 (판매중지 상품은 백엔드가 404를 준다)
async function ProductDetail({ params }: { params: Promise<{ id: string }> }) {
  const { id } = await params;
  if (!/^\d+$/.test(id)) notFound();

  let product: CustomerProduct;
  try {
    product = await getProduct(Number(id));
  } catch (e) {
    if (e instanceof ApiError && e.status === 404) notFound();
    return (
      <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
        {e instanceof ApiError ? e.message : "상품을 불러오지 못했습니다."}
      </p>
    );
  }

  return (
    <article className="grid gap-8 md:grid-cols-2">
      <div className="relative flex aspect-square w-full max-w-sm items-center justify-center overflow-hidden rounded-lg bg-zinc-100 md:max-w-none dark:bg-zinc-900">
        {/* 768px 이상은 2열 중 왼쪽(최대 480px), 그 아래는 최대 384px(max-w-sm) */}
        <ProductImage
          src={product.imageUrl}
          alt={product.name}
          sizes="(min-width: 1024px) 480px, (min-width: 768px) 50vw, 384px"
          eager
        />
      </div>
      <div className="flex flex-col gap-3">
        {product.origin && <p className="text-sm text-zinc-500">{product.origin}</p>}
        <h1 className="text-2xl font-semibold">{product.name}</h1>
        <p className="text-xl font-semibold">{formatPrice(product.price)}</p>
        {product.description && (
          <p className="whitespace-pre-line border-t border-zinc-200 pt-4 text-zinc-600 dark:border-zinc-800 dark:text-zinc-400">
            {product.description}
          </p>
        )}
        <AddToCart product={product} />
      </div>
    </article>
  );
}

function ProductDetailSkeleton() {
  return (
    <div aria-busy="true" className="grid gap-8 md:grid-cols-2">
      <div className="aspect-square animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
      <div className="space-y-3">
        <div className="h-4 w-1/4 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
        <div className="h-7 w-2/3 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
        <div className="h-6 w-1/3 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
      </div>
    </div>
  );
}
