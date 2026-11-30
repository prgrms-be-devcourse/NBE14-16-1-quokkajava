import Link from "next/link";

export default function ProductNotFound() {
  return (
    <section className="flex flex-col items-start gap-4 py-16">
      <h1 className="text-2xl font-semibold">상품을 찾을 수 없습니다</h1>
      <p className="text-sm text-zinc-500">주소가 잘못되었거나 없는 상품입니다.</p>
      <Link href="/admin/products" className="text-sm underline">
        상품 목록으로
      </Link>
    </section>
  );
}
