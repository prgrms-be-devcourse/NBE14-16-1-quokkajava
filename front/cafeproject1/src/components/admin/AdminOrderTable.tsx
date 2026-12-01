import { ApiError } from "@/lib/api/client";
import { DEFAULT_PAGE_SIZE, PAGE_SIZES, getAdminOrders, type AdminOrderPage } from "@/lib/api/adminOrder";
import AdminOrderList from "./AdminOrderList";
import AdminOrderPagination from "./AdminOrderPagination";
import PageSizeSelect from "./PageSizeSelect";

type SearchParams = Record<string, string | string[] | undefined>;

// URL의 page는 사람이 읽는 1부터, API의 page는 0부터
function parsePage(value: string | string[] | undefined): number {
  const n = typeof value === "string" ? Number(value) : NaN;
  return Number.isInteger(n) && n >= 1 ? n : 1;
}

// 고를 수 있는 크기가 아니면 기본값
function parseSize(value: string | string[] | undefined): number {
  const n = typeof value === "string" ? Number(value) : NaN;
  return (PAGE_SIZES as readonly number[]).includes(n) ? n : DEFAULT_PAGE_SIZE;
}

type Props = {
  searchParams: Promise<SearchParams>;
};

export default async function AdminOrderTable({ searchParams }: Props) {
  const params = await searchParams;
  const page = parsePage(params.page);
  const size = parseSize(params.size);

  let result: AdminOrderPage | null = null;
  let error: string | null = null;
  try {
    result = await getAdminOrders(page - 1, size);
  } catch (e) {
    error = e instanceof ApiError ? e.message : "주문 목록을 불러오지 못했습니다.";
  }

  if (error || !result) return <p role="alert">{error}</p>;

  return (
    <>
      <p>
        총 {result.totalElements}건 <PageSizeSelect size={size} />
      </p>
      {result.content.length === 0 ? <p>주문이 없습니다.</p> : <AdminOrderList orders={result.content} />}
      <AdminOrderPagination params={params} page={page} size={size} totalPages={result.totalPages} />
    </>
  );
}

export function AdminOrderTableSkeleton() {
  return <p>불러오는 중...</p>;
}
