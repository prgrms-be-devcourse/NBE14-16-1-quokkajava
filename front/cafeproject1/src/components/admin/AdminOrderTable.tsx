import Link from "next/link";
import Pagination from "@/components/Pagination";
import { ApiError } from "@/lib/api/client";
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZES,
  SEARCH_TYPE_LABEL,
  getAdminOrders,
  type AdminOrderFilter,
  type AdminOrderSearchType,
} from "@/lib/api/adminOrder";
import { parsePage } from "@/lib/pagination";
import { ORDER_STATUS_LABEL, type Order, type OrderStatus } from "@/types/order";
import type { PageDto } from "@/types/page";
import AdminOrderFilterBar from "./AdminOrderFilterBar";
import AdminOrderList from "./AdminOrderList";
import PageSizeSelect from "./PageSizeSelect";

type SearchParam = string | string[] | undefined;
type SearchParams = Record<string, SearchParam>;

// 고를 수 있는 크기가 아니면 기본값
function parseSize(value: SearchParam): number {
  const n = typeof value === "string" ? Number(value) : NaN;
  return (PAGE_SIZES as readonly number[]).includes(n) ? n : DEFAULT_PAGE_SIZE;
}

// 모르는 상태 값은 필터 없음으로 본다 (그대로 보내면 백엔드가 400)
function parseStatus(value: SearchParam): OrderStatus | undefined {
  return typeof value === "string" && value in ORDER_STATUS_LABEL ? (value as OrderStatus) : undefined;
}

// 실제로 있는 날짜(YYYY-MM-DD)만 받는다. 2026-13-01 같은 값은 필터 없음
function parseDate(value: SearchParam): string | undefined {
  if (typeof value !== "string" || !/^\d{4}-\d{2}-\d{2}$/.test(value)) return undefined;
  const date = new Date(`${value}T00:00:00Z`);
  return !isNaN(date.getTime()) && date.toISOString().startsWith(value) ? value : undefined;
}

// 모르는 검색 기준이거나 검색어가 비면 검색 없음
function parseSearch(type: SearchParam, keyword: SearchParam): Pick<AdminOrderFilter, "searchType" | "keyword"> {
  const trimmed = typeof keyword === "string" ? keyword.trim() : "";
  if (!trimmed || typeof type !== "string" || !(type in SEARCH_TYPE_LABEL)) return {};
  return { searchType: type as AdminOrderSearchType, keyword: trimmed };
}

// 필터·크기를 유지한 페이지 주소. 정리된 값만 넣어 URL의 잘못된 값이 링크로 퍼지지 않게 한다
function pageHref(filter: AdminOrderFilter, size: number, page: number): string {
  const query = new URLSearchParams();
  if (filter.status) query.set("status", filter.status);
  if (filter.deliveryDate) query.set("deliveryDate", filter.deliveryDate);
  if (filter.searchType && filter.keyword) {
    query.set("searchType", filter.searchType);
    query.set("keyword", filter.keyword);
  }
  if (size !== DEFAULT_PAGE_SIZE) query.set("size", String(size));
  if (page > 1) query.set("page", String(page));
  const qs = query.toString();
  return qs ? `/admin/orders?${qs}` : "/admin/orders";
}

type Props = {
  searchParams: Promise<SearchParams>;
};

export default async function AdminOrderTable({ searchParams }: Props) {
  const params = await searchParams;
  const page = parsePage(params.page);
  const size = parseSize(params.size);
  const filter: AdminOrderFilter = {
    status: parseStatus(params.status),
    deliveryDate: parseDate(params.deliveryDate),
    ...parseSearch(params.searchType, params.keyword),
  };
  const filtered = Boolean(filter.status || filter.deliveryDate || filter.keyword);

  let result: PageDto<Order> | null = null;
  let error: string | null = null;
  try {
    result = await getAdminOrders(filter, page - 1, size);
  } catch (e) {
    error = e instanceof ApiError ? e.message : "주문 목록을 불러오지 못했습니다.";
  }

  return (
    <div className="flex min-w-0 flex-col gap-4">
      <AdminOrderFilterBar
        status={filter.status}
        deliveryDate={filter.deliveryDate}
        searchType={filter.searchType}
        keyword={filter.keyword}
      />
      {error || !result ? (
        <p role="alert" className="rounded-md bg-red-50 p-4 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
          {error}
        </p>
      ) : (
        <>
          <div className="flex items-center justify-between gap-3">
            <p className="text-sm text-zinc-500">
              총 <span className="tabular-nums">{result.totalElements}</span>건
            </p>
            <PageSizeSelect size={size} />
          </div>
          {result.content.length === 0 && result.totalElements > 0 ? (
            // 마지막 페이지를 넘는 주소로 들어온 경우
            <p className="py-16 text-center text-zinc-500">
              해당 페이지에 주문이 없습니다.{" "}
              <Link href={pageHref(filter, size, 1)} className="underline">
                첫 페이지로
              </Link>
            </p>
          ) : result.content.length === 0 ? (
            <p className="py-16 text-center text-zinc-500">
              {filtered ? "조건에 맞는 주문이 없습니다." : "주문이 없습니다."}
            </p>
          ) : (
            <AdminOrderList orders={result.content} />
          )}
          <Pagination page={page} totalPages={result.totalPages} hrefFor={(n) => pageHref(filter, size, n)} />
        </>
      )}
    </div>
  );
}

export function AdminOrderTableSkeleton() {
  return (
    <div aria-busy="true" aria-label="주문 불러오는 중" className="flex flex-col gap-4">
      <div className="h-9 w-80 max-w-full animate-pulse rounded-md bg-zinc-100 dark:bg-zinc-900" />
      <div className="h-64 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
    </div>
  );
}
