import { formatPrice } from "@/lib/format";
import type { CustomerProduct } from "@/types/product";
import ProductImage from "./ProductImage";

export default function ProductCard({ product, eager = false }: { product: CustomerProduct; eager?: boolean }) {
  return (
    <article className="flex h-full flex-col overflow-hidden rounded-lg border border-zinc-200 dark:border-zinc-800">
      <div className="relative flex aspect-square items-center justify-center bg-zinc-100 dark:bg-zinc-900">
        {/* 그리드: 1024px 이상 4열(약 240px), 640px 이상 3열, 그 아래 2열 */}
        <ProductImage
          src={product.imageUrl}
          alt={product.name}
          sizes="(min-width: 1024px) 240px, (min-width: 640px) 33vw, 50vw"
          eager={eager}
        />
      </div>
      <div className="flex flex-1 flex-col gap-1 p-4">
        {product.origin && (
          <p className="text-xs text-zinc-500">{product.origin}</p>
        )}
        <h2 className="font-semibold">{product.name}</h2>
        {product.description && (
          <p className="line-clamp-2 text-sm text-zinc-600 dark:text-zinc-400">
            {product.description}
          </p>
        )}
        <p className="mt-auto pt-2 font-semibold">{formatPrice(product.price)}</p>
      </div>
    </article>
  );
}
