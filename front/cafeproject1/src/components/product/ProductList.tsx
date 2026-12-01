import Link from "next/link";
import { ApiError } from "@/lib/api/client";
import { getProducts } from "@/lib/api/product";
import { parsePage } from "@/lib/pagination";
import type { CustomerProduct } from "@/types/product";
import type { PageResponse } from "@/types/page";
import Pagination from "@/components/Pagination";
import ProductCard from "./ProductCard";

const GRID = "grid grid-cols-2 gap-4 sm:grid-cols-3 lg:grid-cols-4";

const pageHref = (page: number) => (page <= 1 ? "/" : `/?page=${page}`);

type Props = {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

// 판매 중인 상품 목록 (요청마다 새로 불러온다 → 페이지에서 Suspense로 감싼다)
// ?page=1부터, 한 페이지에 12개 (#199)
export default async function ProductList({ searchParams }: Props) {
  const page = parsePage((await searchParams).page);

  let result: PageResponse<CustomerProduct>;
  try {
    result = await getProducts(page - 1);
  } catch (e) {
    const message = e instanceof ApiError ? e.message : "상품을 불러오지 못했습니다.";
    return (
      <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
        {message}
      </p>
    );
  }

  const products = result.content;

  if (result.totalElements === 0) {
    return <p className="py-16 text-center text-zinc-500">판매 중인 상품이 없습니다.</p>;
  }

  // 마지막 페이지를 넘는 주소로 들어온 경우
  if (products.length === 0) {
    return (
      <p className="py-16 text-center text-zinc-500">
        해당 페이지에 상품이 없습니다.{" "}
        <Link href={pageHref(1)} className="underline">
          첫 페이지로
        </Link>
      </p>
    );
  }

  return (
    <div className="flex flex-col gap-8">
      <ul className={GRID}>
        {products.map((product, index) => (
          <li key={product.id}>
            <Link href={`/products/${product.id}`} className="block h-full rounded-lg transition hover:opacity-80 focus-visible:outline-2">
              {/* 첫 줄(데스크톱 4열)은 처음 화면에 보이므로 먼저 불러온다 */}
              <ProductCard product={product} eager={index < 4} />
            </Link>
          </li>
        ))}
      </ul>
      <Pagination page={page} totalPages={result.totalPages} hrefFor={pageHref} />
    </div>
  );
}

export function ProductListSkeleton() {
  return (
    <ul className={GRID} aria-busy="true" aria-label="상품 불러오는 중">
      {Array.from({ length: 4 }, (_, i) => (
        <li key={i} className="overflow-hidden rounded-lg border border-zinc-200 dark:border-zinc-800">
          <div className="aspect-square animate-pulse bg-zinc-100 dark:bg-zinc-900" />
          <div className="space-y-2 p-4">
            <div className="h-3 w-1/3 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
            <div className="h-4 w-2/3 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
            <div className="h-4 w-1/4 animate-pulse rounded bg-zinc-100 dark:bg-zinc-900" />
          </div>
        </li>
      ))}
    </ul>
  );
}
