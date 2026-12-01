const priceFormatter = new Intl.NumberFormat("ko-KR");

// 5000 → "5,000원"
export function formatPrice(price: number): string {
  return `${priceFormatter.format(price)}원`;
}

// "2026-11-30T17:14:24.008851" → "2026-11-30 17:14" (백엔드 LocalDateTime 문자열)
export function formatDateTime(value: string): string {
  return value.replace("T", " ").slice(0, 16);
}

// "2026-12-01" → "12월 1일 배송 시작" (백엔드 LocalDate 문자열)
export function formatDeliveryDate(date: string): string {
  const [, month, day] = date.split("-");
  return `${Number(month)}월 ${Number(day)}일 배송 시작`;
}
