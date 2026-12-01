import Link from "next/link";

const BLOCK = 10;

type Props = {
  baseQuery: Record<string, string>; // 필터·크기처럼 페이지를 넘겨도 유지할 쿼리
  page: number; // 1부터
  totalPages: number;
};

function hrefFor(baseQuery: Props["baseQuery"], page: number): string {
  const query = new URLSearchParams(baseQuery);
  if (page > 1) query.set("page", String(page));
  const qs = query.toString();
  return qs ? `/admin/orders?${qs}` : "/admin/orders";
}

// 페이지 번호를 10개씩 묶어 보여주고, 이전/다음은 앞뒤 묶음으로 이동한다
export default function AdminOrderPagination({ baseQuery, page, totalPages }: Props) {
  if (totalPages <= 1) return null;

  // ?page=99처럼 마지막 페이지를 넘긴 주소에서도 번호 묶음은 마지막 페이지 기준으로 보여준다
  const current = Math.min(page, totalPages);
  const blockStart = Math.floor((current - 1) / BLOCK) * BLOCK + 1;
  const blockEnd = Math.min(blockStart + BLOCK - 1, totalPages);
  const pages = Array.from({ length: blockEnd - blockStart + 1 }, (_, i) => blockStart + i);

  return (
    <nav aria-label="주문 목록 페이지">
      {blockStart > 1 && <Link href={hrefFor(baseQuery, blockStart - 1)}>이전</Link>}
      {pages.map((p) =>
        p === page ? (
          <span key={p} aria-current="page">
            <strong> {p} </strong>
          </span>
        ) : (
          <Link key={p} href={hrefFor(baseQuery, p)}>
            {" "}
            {p}{" "}
          </Link>
        ),
      )}
      {blockEnd < totalPages && <Link href={hrefFor(baseQuery, blockEnd + 1)}>다음</Link>}
    </nav>
  );
}
