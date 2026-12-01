import Link from "next/link";

export default function OrderNotFound() {
  return (
    <section className="flex flex-col items-start gap-4 py-16">
      <h1 className="text-2xl font-semibold">주문을 찾을 수 없습니다</h1>
      <p className="text-sm text-zinc-500">주문 번호를 다시 확인해 주세요.</p>
      <Link href="/orders" className="text-sm underline">
        내 주문으로
      </Link>
    </section>
  );
}