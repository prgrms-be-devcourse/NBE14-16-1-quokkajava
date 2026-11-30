"use client";

import { useRouter } from "next/navigation";
import { useState } from "react";
import { MAX_QUANTITY, addToCart } from "@/lib/cart";
import { formatPrice } from "@/lib/format";
import type { CustomerProduct } from "@/types/product";

// 상세 페이지의 수량 선택 + 장바구니 담기 (#93, #94)
// 담은 뒤 장바구니 화면(/cart)으로 이동한다
export default function AddToCart({ product }: { product: CustomerProduct }) {
  const router = useRouter();
  const [quantity, setQuantity] = useState(1);
  const [error, setError] = useState<string | null>(null);

  function change(next: number) {
    if (Number.isNaN(next)) return;
    setQuantity(Math.min(Math.max(Math.trunc(next), 1), MAX_QUANTITY));
  }

  function handleAdd() {
    setError(null);
    try {
      addToCart(
        { productId: product.id, name: product.name, price: product.price, imageUrl: product.imageUrl },
        quantity,
      );
      router.push("/cart");
    } catch {
      setError("장바구니에 담지 못했습니다. 브라우저 저장소를 사용할 수 있는지 확인하세요.");
    }
  }

  const stepBtn =
    "flex h-9 w-9 items-center justify-center text-lg hover:bg-zinc-100 disabled:opacity-40 dark:hover:bg-zinc-900";

  return (
    <div className="flex flex-col gap-3 border-t border-zinc-200 pt-4 dark:border-zinc-800">
      <div className="flex items-center justify-between">
        <span className="text-sm text-zinc-500">수량</span>
        <div className="flex items-center overflow-hidden rounded-md border border-zinc-300 dark:border-zinc-700">
          <button
            type="button"
            onClick={() => change(quantity - 1)}
            disabled={quantity <= 1}
            aria-label="수량 줄이기"
            className={stepBtn}
          >
            −
          </button>
          <input
            type="number"
            inputMode="numeric"
            min={1}
            max={MAX_QUANTITY}
            value={quantity}
            onChange={(e) => change(e.target.valueAsNumber)}
            aria-label="수량"
            className="h-9 w-14 border-x border-zinc-300 bg-transparent text-center text-sm outline-none dark:border-zinc-700"
          />
          <button
            type="button"
            onClick={() => change(quantity + 1)}
            disabled={quantity >= MAX_QUANTITY}
            aria-label="수량 늘리기"
            className={stepBtn}
          >
            +
          </button>
        </div>
      </div>

      <div className="flex items-center justify-between">
        <span className="text-sm text-zinc-500">합계</span>
        <span className="text-lg font-semibold">{formatPrice(product.price * quantity)}</span>
      </div>

      <button
        type="button"
        onClick={handleAdd}
        className="rounded-md bg-zinc-900 py-3 text-sm font-medium text-white hover:bg-zinc-700 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
      >
        장바구니 담기
      </button>
      {error && (
        <p role="alert" className="text-xs text-red-600 dark:text-red-400">
          {error}
        </p>
      )}
    </div>
  );
}
