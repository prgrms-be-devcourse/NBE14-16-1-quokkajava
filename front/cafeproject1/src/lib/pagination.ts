// 화면 주소의 ?page= 값 → 1부터 시작하는 페이지 번호 (숫자가 아니거나 1보다 작으면 1)
export function parsePage(value: string | string[] | undefined): number {
  if (typeof value !== "string" || !/^\d+$/.test(value)) return 1;
  return Math.max(Number(value), 1);
}

// 현재 페이지를 가운데 두고 보여 줄 페이지 번호들 (최대 count개)
export function pageWindow(current: number, totalPages: number, count = 5): number[] {
  const half = Math.floor(count / 2);
  const start = Math.max(1, Math.min(current - half, totalPages - count + 1));
  const end = Math.min(totalPages, start + count - 1);
  return Array.from({ length: end - start + 1 }, (_, i) => start + i);
}
