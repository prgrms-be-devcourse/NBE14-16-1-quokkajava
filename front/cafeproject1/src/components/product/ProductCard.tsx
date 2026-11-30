import { formatPrice } from "@/lib/format";
import type { CustomerProduct } from "@/types/product";
import ProductImage from "./ProductImage";

export default function ProductCard({ product }: { product: CustomerProduct }) {
  return (
    <article className="flex h-full flex-col overflow-hidden rounded-lg border border-zinc-200 dark:border-zinc-800">
      <div className="flex aspect-square items-center justify-center bg-zinc-100 dark:bg-zinc-900">
        <ProductImage src={product.imageUrl} alt={product.name} />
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
