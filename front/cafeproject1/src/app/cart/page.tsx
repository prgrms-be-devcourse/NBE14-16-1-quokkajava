"use client";

import Link from "next/link";
import ProductImage from "@/components/product/ProductImage";
import { MAX_QUANTITY, getCart, removeFromCart, updateQuantity, type CartItem } from "@/lib/cart";
import { formatPrice } from "@/lib/format";
import { useCart } from "@/lib/useCart";

// 장바구니 (#67): 수량 변경, 빼기, 총액, 결제하기 / 비었으면 결제 불가 (#70)
export default function CartPage() {
  const { items, totalPrice, totalQuantity } = useCart();

  return (
    <section className="flex flex-col gap-6">
      <h1 className="text-2xl font-semibold">장바구니</h1>

      {items === null ? (
        <div aria-busy="true" className="h-24 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />
      ) : items.length === 0 ? (
        <EmptyCart />
      ) : (
        <>
          <ul className="divide-y divide-zinc-200 border-y border-zinc-200 dark:divide-zinc-800 dark:border-zinc-800">
            {items.map((item) => (
              <CartRow key={item.productId} item={item} />
            ))}
          </ul>

          <div className="flex flex-col gap-4 rounded-lg bg-zinc-50 p-5 dark:bg-zinc-900">
            <div className="flex items-center justify-between text-sm text-zinc-500">
              <span>상품 수량</span>
              <span>{totalQuantity}개</span>
            </div>
            <div className="flex items-center justify-between">
              <span className="font-medium">총 결제 금액</span>
              <span className="text-xl font-semibold">{formatPrice(totalPrice)}</span>
            </div>
            <p className="text-xs text-zinc-500">
              표시 금액은 담을 때의 가격이며, 최종 금액은 주문할 때 다시 계산됩니다.
            </p>
            <Link
              href="/order"
              className="rounded-md bg-zinc-900 py-3 text-center text-sm font-medium text-white hover:bg-zinc-700 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
            >
              결제하기
            </Link>
          </div>
        </>
      )}
    </section>
  );
}

function EmptyCart() {
  return (
    <div className="flex flex-col items-center gap-4 rounded-lg border border-dashed border-zinc-300 py-16 text-center dark:border-zinc-700">
      <p className="text-zinc-500">장바구니가 비어 있습니다.</p>
      <Link href="/" className="text-sm font-medium hover:underline">
        상품 보러 가기 →
      </Link>
    </div>
  );
}

function CartRow({ item }: { item: CartItem }) {
  const stepBtn =
    "flex h-8 w-8 items-center justify-center hover:bg-zinc-100 disabled:opacity-40 dark:hover:bg-zinc-800";

  function change(next: number) {
    if (Number.isNaN(next)) return;
    updateQuantity(item.productId, Math.max(next, 1)); // 0으로 지우는 건 "빼기" 버튼으로만
  }

  // +/−는 화면 값이 아니라 저장된 최신 수량 기준 (빠르게 연속 클릭해도 누락 없음)
  function step(delta: number) {
    const current = getCart().find((c) => c.productId === item.productId)?.quantity ?? item.quantity;
    change(current + delta);
  }

  return (
    <li className="flex items-center gap-4 py-4">
      <Link
        href={`/products/${item.productId}`}
        className="relative flex h-16 w-16 shrink-0 items-center justify-center overflow-hidden rounded-md bg-zinc-100 dark:bg-zinc-900"
      >
        {/* #188 next/image 전환: 칸 크기(64px)를 sizes로 알려 주고, fill 방식이라 칸에 relative 필요 */}
        <ProductImage src={item.imageUrl} alt={item.name} sizes="64px" fallbackClassName="text-[10px]" />
      </Link>

      <div className="flex min-w-0 flex-1 flex-col gap-1">
        <Link href={`/products/${item.productId}`} className="truncate font-medium hover:underline">
          {item.name}
        </Link>
        <span className="text-sm text-zinc-500">{formatPrice(item.price)}</span>
      </div>

      <div className="flex items-center overflow-hidden rounded-md border border-zinc-300 text-sm dark:border-zinc-700">
        <button
          type="button"
          onClick={() => step(-1)}
          disabled={item.quantity <= 1}
          aria-label={`${item.name} 수량 줄이기`}
          className={stepBtn}
        >
          −
        </button>
        <input
          type="number"
          inputMode="numeric"
          min={1}
          max={MAX_QUANTITY}
          value={item.quantity}
          onChange={(e) => change(e.target.valueAsNumber)}
          aria-label={`${item.name} 수량`}
          className="h-8 w-12 border-x border-zinc-300 bg-transparent text-center outline-none dark:border-zinc-700"
        />
        <button
          type="button"
          onClick={() => step(1)}
          disabled={item.quantity >= MAX_QUANTITY}
          aria-label={`${item.name} 수량 늘리기`}
          className={stepBtn}
        >
          +
        </button>
      </div>

      <span className="hidden w-24 text-right font-medium sm:block">
        {formatPrice(item.price * item.quantity)}
      </span>

      <button
        type="button"
        onClick={() => removeFromCart(item.productId)}
        aria-label={`${item.name} 빼기`}
        className="text-sm text-zinc-400 hover:text-red-600"
      >
        ✕
      </button>
    </li>
  );
}
