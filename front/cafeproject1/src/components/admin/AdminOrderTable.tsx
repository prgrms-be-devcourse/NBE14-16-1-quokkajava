import { ApiError } from "@/lib/api/client";
import {
  DEFAULT_PAGE_SIZE,
  PAGE_SIZES,
  getAdminOrders,
  type AdminOrderFilter,
  type AdminOrderPage,
} from "@/lib/api/adminOrder";
import { ORDER_STATUS_LABEL, type OrderStatus } from "@/types/order";
import AdminOrderFilterBar from "./AdminOrderFilterBar";
import AdminOrderList from "./AdminOrderList";
import AdminOrderPagination from "./AdminOrderPagination";
import PageSizeSelect from "./PageSizeSelect";

type SearchParam = string | string[] | undefined;
type SearchParams = Record<string, SearchParam>;

// URL의 page는 사람이 읽는 1부터, API의 page는 0부터
function parsePage(value: SearchParam): number {
  const n = typeof value === "string" ? Number(value) : NaN;
  return Number.isInteger(n) && n >= 1 ? n : 1;
}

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

// 페이지 링크에 이어 붙일 쿼리. 정리된 값만 넣어 URL의 잘못된 값이 링크로 퍼지지 않게 한다
function toBaseQuery(filter: AdminOrderFilter, size: number): Record<string, string> {
  const query: Record<string, string> = {};
  if (filter.status) query.status = filter.status;
  if (filter.deliveryDate) query.deliveryDate = filter.deliveryDate;
  if (size !== DEFAULT_PAGE_SIZE) query.size = String(size);
  return query;
}

type Props = {
  searchParams: Promise<SearchParams>;
};

export default async function AdminOrderTable({ searchParams }: Props) {
  const params = await searchParams;
  const page = parsePage(params.page);
  const size = parseSize(params.size);
  const filter: AdminOrderFilter = { status: parseStatus(params.status), deliveryDate: parseDate(params.deliveryDate) };
  const filtered = Boolean(filter.status || filter.deliveryDate);

  let result: AdminOrderPage | null = null;
  let error: string | null = null;
  try {
    result = await getAdminOrders(filter, page - 1, size);
  } catch (e) {
    error = e instanceof ApiError ? e.message : "주문 목록을 불러오지 못했습니다.";
  }

  return (
    <>
      <AdminOrderFilterBar status={filter.status} deliveryDate={filter.deliveryDate} />
      {error || !result ? (
        <p role="alert">{error}</p>
      ) : (
        <>
          <p>
            총 {result.totalElements}건 <PageSizeSelect size={size} />
          </p>
          {result.content.length === 0 ? (
            <p>{filtered ? "조건에 맞는 주문이 없습니다." : "주문이 없습니다."}</p>
          ) : (
            <AdminOrderList orders={result.content} />
          )}
          <AdminOrderPagination baseQuery={toBaseQuery(filter, size)} page={page} totalPages={result.totalPages} />
        </>
      )}
    </>
  );
}

export function AdminOrderTableSkeleton() {
  return <p>불러오는 중...</p>;
}
