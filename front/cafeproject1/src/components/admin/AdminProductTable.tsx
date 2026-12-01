import Link from "next/link";
import { ApiError } from "@/lib/api/client";
import { getAdminProducts } from "@/lib/api/product";
import { formatDateTime, formatPrice } from "@/lib/format";
import { parsePage } from "@/lib/pagination";
import type { AdminProduct } from "@/types/product";
import type { PageResponse } from "@/types/page";
import Pagination from "@/components/Pagination";
import ProductImage from "@/components/product/ProductImage";
import OnSaleToggle from "./OnSaleToggle";

type Filter = "all" | "onSale" | "stopped";

const FILTERS: { key: Filter; label: string; href: string }[] = [
  { key: "all", label: "전체", href: "/admin/products" },
  { key: "onSale", label: "판매중", href: "/admin/products?onSale=true" },
  { key: "stopped", label: "판매중지", href: "/admin/products?onSale=false" },
];

// ?onSale=true|false 쿼리 → API 인자
function parseOnSale(value: string | string[] | undefined): boolean | undefined {
  if (value === "true") return true;
  if (value === "false") return false;
  return undefined;
}

// 필터를 유지한 채 페이지만 바꾼 주소 (1페이지는 page를 생략)
function pageHref(onSale: boolean | undefined, page: number): string {
  const query = new URLSearchParams();
  if (onSale !== undefined) query.set("onSale", String(onSale));
  if (page > 1) query.set("page", String(page));
  const qs = query.toString();
  return qs ? `/admin/products?${qs}` : "/admin/products";
}

function toFilter(onSale: boolean | undefined): Filter {
  if (onSale === true) return "onSale";
  if (onSale === false) return "stopped";
  return "all";
}

// 등록/수정 후 돌아왔을 때 보여줄 안내 (?created=5, ?updated=5)
function toNotice(params: Record<string, string | string[] | undefined>): string | null {
  const id = (v: string | string[] | undefined) => (typeof v === "string" && /^\d+$/.test(v) ? v : null);
  const created = id(params.created);
  if (created) return `${created}번 상품이 등록되었습니다.`;
  const updated = id(params.updated);
  if (updated) return `${updated}번 상품이 수정되었습니다.`;
  return null;
}

type Props = {
  searchParams: Promise<Record<string, string | string[] | undefined>>;
};

export default async function AdminProductTable({ searchParams }: Props) {
  const params = await searchParams;
  const onSale = parseOnSale(params.onSale);
  const notice = toNotice(params);
  const active = toFilter(onSale);
  const page = parsePage(params.page);

  let result: PageResponse<AdminProduct> | null = null;
  let error: string | null = null;
  try {
    result = await getAdminProducts({ onSale, page: page - 1 });
  } catch (e) {
    error = e instanceof ApiError ? e.message : "상품을 불러오지 못했습니다.";
  }
  const products = result?.content ?? [];

  return (
    <div className="flex min-w-0 flex-col gap-4">
      <nav className="flex gap-2" aria-label="판매 상태 필터">
        {FILTERS.map((f) => (
          <Link
            key={f.key}
            href={f.href}
            aria-current={f.key === active ? "page" : undefined}
            className={
              f.key === active
                ? "rounded-full bg-zinc-900 px-4 py-1.5 text-sm text-white dark:bg-zinc-100 dark:text-zinc-900"
                : "rounded-full border border-zinc-300 px-4 py-1.5 text-sm hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900"
            }
          >
            {f.label}
          </Link>
        ))}
      </nav>

      {notice && (
        <p role="status" className="rounded-md bg-green-50 p-4 text-sm text-green-700 dark:bg-green-950 dark:text-green-300">
          {notice}
        </p>
      )}

      {error && (
        <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
          {error}
        </p>
      )}

      {result && result.totalElements === 0 && (
        <p className="py-16 text-center text-zinc-500">해당하는 상품이 없습니다.</p>
      )}

      {/* 마지막 페이지를 넘는 주소로 들어온 경우 */}
      {result && result.totalElements > 0 && products.length === 0 && (
        <p className="py-16 text-center text-zinc-500">
          해당 페이지에 상품이 없습니다.{" "}
          <Link href={pageHref(onSale, 1)} className="underline">
            첫 페이지로
          </Link>
        </p>
      )}

      {result && (
        <p className="text-sm text-zinc-500">
          총 <span className="tabular-nums">{result.totalElements}</span>개
        </p>
      )}

      {products.length > 0 && (
        <div className="relative overflow-x-auto rounded-lg border border-zinc-200 dark:border-zinc-800">
          <table className="w-full min-w-[640px] text-left text-sm">
            <thead className="whitespace-nowrap bg-zinc-50 text-xs text-zinc-500 dark:bg-zinc-900">
              <tr>
                <th className="px-4 py-3 font-medium">ID</th>
                <th className="px-4 py-3 font-medium">상품</th>
                <th className="px-4 py-3 text-right font-medium">가격</th>
                <th className="px-4 py-3 font-medium">상태</th>
                <th className="px-4 py-3 font-medium">수정일</th>
                <th className="px-4 py-3 font-medium">
                  <span className="sr-only">관리</span>
                </th>
              </tr>
            </thead>
            <tbody className="divide-y divide-zinc-200 dark:divide-zinc-800">
              {products.map((p) => (
                <tr key={p.id} className={p.onSale ? undefined : "text-zinc-400"}>
                  <td className="px-4 py-3 tabular-nums">{p.id}</td>
                  <td className="px-4 py-3">
                    <div className="flex items-center gap-3">
                      <div className="relative flex h-10 w-10 shrink-0 items-center justify-center overflow-hidden rounded bg-zinc-100 dark:bg-zinc-900">
                        <ProductImage src={p.imageUrl} alt="" sizes="40px" fallbackText="없음" fallbackClassName="text-[10px]" />
                      </div>
                      <div>
                        <Link href={`/admin/products/${p.id}/edit`} className="font-medium hover:underline">
                          {p.name}
                        </Link>
                        {p.origin && <p className="text-xs text-zinc-500">{p.origin}</p>}
                      </div>
                    </div>
                  </td>
                  <td className="whitespace-nowrap px-4 py-3 text-right tabular-nums">{formatPrice(p.price)}</td>
                  <td className="whitespace-nowrap px-4 py-3">
                    <span
                      className={
                        p.onSale
                          ? "rounded-full bg-green-100 px-2 py-0.5 text-xs text-green-700 dark:bg-green-950 dark:text-green-300"
                          : "rounded-full bg-zinc-100 px-2 py-0.5 text-xs text-zinc-500 dark:bg-zinc-900"
                      }
                    >
                      {p.onSale ? "판매중" : "판매중지"}
                    </span>
                  </td>
                  <td className="whitespace-nowrap px-4 py-3 tabular-nums text-zinc-500">{formatDateTime(p.modifyDate)}</td>
                  <td className="px-4 py-3 text-right">
                    <div className="flex items-start justify-end gap-2">
                      <Link
                        href={`/admin/products/${p.id}/edit`}
                        className="whitespace-nowrap rounded-md border border-zinc-300 px-3 py-1 text-xs hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900"
                      >
                        수정
                      </Link>
                      <OnSaleToggle id={p.id} name={p.name} onSale={p.onSale} />
                    </div>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}

      {result && (
        <Pagination page={page} totalPages={result.totalPages} hrefFor={(n) => pageHref(onSale, n)} />
      )}
    </div>
  );
}

export function AdminProductTableSkeleton() {
  return (
    <div aria-busy="true" aria-label="상품 불러오는 중" className="flex flex-col gap-4">
      <div className="h-8 w-64 animate-pulse rounded-full bg-zinc-100 dark:bg-zinc-900" />
      <div className="h-64 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
    </div>
  );
}
