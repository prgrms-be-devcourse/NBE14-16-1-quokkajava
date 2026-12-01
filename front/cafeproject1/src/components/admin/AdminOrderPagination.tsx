import Link from "next/link";
import { DEFAULT_PAGE_SIZE } from "@/lib/api/adminOrder";

const BLOCK = 10;

type Props = {
  params: Record<string, string | string[] | undefined>;
  page: number; // 1부터
  size: number; // 실제로 적용된 크기 (URL의 잘못된 값은 이미 기본값으로 바뀜)
  totalPages: number;
};

// 다른 쿼리(이후 필터)는 그대로 두고 page만 바꾼 주소
function hrefFor(params: Props["params"], size: number, page: number): string {
  const query = new URLSearchParams();
  for (const [key, value] of Object.entries(params)) {
    if (typeof value === "string" && key !== "page" && key !== "size") query.set(key, value);
  }
  if (size !== DEFAULT_PAGE_SIZE) query.set("size", String(size));
  if (page > 1) query.set("page", String(page));
  const qs = query.toString();
  return qs ? `/admin/orders?${qs}` : "/admin/orders";
}

// 페이지 번호를 10개씩 묶어 보여주고, 이전/다음은 앞뒤 묶음으로 이동한다
export default function AdminOrderPagination({ params, page, size, totalPages }: Props) {
  if (totalPages <= 1) return null;

  // ?page=99처럼 마지막 페이지를 넘긴 주소에서도 번호 묶음은 마지막 페이지 기준으로 보여준다
  const current = Math.min(page, totalPages);
  const blockStart = Math.floor((current - 1) / BLOCK) * BLOCK + 1;
  const blockEnd = Math.min(blockStart + BLOCK - 1, totalPages);
  const pages = Array.from({ length: blockEnd - blockStart + 1 }, (_, i) => blockStart + i);

  return (
    <nav aria-label="주문 목록 페이지">
      {blockStart > 1 && <Link href={hrefFor(params, size, blockStart - 1)}>이전</Link>}
      {pages.map((p) =>
        p === page ? (
          <span key={p} aria-current="page">
            <strong> {p} </strong>
          </span>
        ) : (
          <Link key={p} href={hrefFor(params, size, p)}>
            {" "}
            {p}{" "}
          </Link>
        ),
      )}
      {blockEnd < totalPages && <Link href={hrefFor(params, size, blockEnd + 1)}>다음</Link>}
    </nav>
  );
}
