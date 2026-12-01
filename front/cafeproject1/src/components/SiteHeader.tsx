import Link from "next/link";

export default function SiteHeader() {
  return (
    <header className="border-b border-zinc-200 dark:border-zinc-800">
      <nav className="mx-auto flex h-14 w-full max-w-5xl items-center justify-between px-4">
        <Link href="/" className="text-lg font-semibold">
          Cafe Project
        </Link>
        <div className="flex gap-4 text-sm">
          <Link href="/" className="hover:underline">
            상품
          </Link>
          <Link href="/cart" className="hover:underline">
            장바구니
          </Link>
          <Link href="/orders" className="hover:underline">
            내 주문
          </Link>
          <Link href="/admin/products" className="hover:underline">
            관리자
          </Link>
        </div>
      </nav>
    </header>
  );
}
