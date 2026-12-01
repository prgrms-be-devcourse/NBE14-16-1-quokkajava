"use client";

import Image from "next/image";
import { useState } from "react";
import { isLocalImagePath } from "@/lib/productImageFile";

type Props = {
  src: string | null;
  alt: string;
  // 화면에 실제로 그려지는 너비. next/image가 이 크기에 맞춰 줄인 이미지를 고른다
  // 예) "40px", "(min-width: 768px) 480px, 100vw"
  sizes: string;
  // 처음 화면에서 가장 큰 이미지(상세 페이지 등)면 true → 먼저 불러온다
  eager?: boolean;
  fallbackText?: string;
  fallbackClassName?: string;
};

// 상품 이미지 (next/image, fill 방식)
// - 감싸는 칸이 크기를 정한다: 칸에 relative와 크기(aspect-square, h-10 w-10 등)를 줘야 한다
// - 칸을 꽉 채우고 비율이 다르면 가운데 기준으로 잘린다 (object-cover)
// - 어떤 주소를 받을지는 백엔드가 정한다. 여기서는 백엔드가 저장한 주소를 그리기만 한다
//   우리 경로는 최적화, https 외부 주소는 최적화 없이, 그 밖의 값이나 불러오기 실패는 대체 문구
export default function ProductImage({
  src,
  alt,
  sizes,
  eager = false,
  fallbackText = "이미지 없음",
  fallbackClassName = "text-sm",
}: Props) {
  const [failedSrc, setFailedSrc] = useState<string | null>(null);

  const local = !!src && isLocalImagePath(src);
  const remote = !!src && src.startsWith("https://");

  if (!src || (!local && !remote) || failedSrc === src) {
    return <span className={`text-zinc-400 ${fallbackClassName}`}>{fallbackText}</span>;
  }

  return (
    <Image
      src={src}
      alt={alt}
      fill
      sizes={sizes}
      // 외부 주소는 우리 서버에서 줄이지 않는다 → next.config.ts 에 외부 도메인을 등록할 필요가 없다
      unoptimized={!local}
      loading={eager ? "eager" : "lazy"}
      fetchPriority={eager ? "high" : "auto"}
      onError={() => setFailedSrc(src)}
      // 하이드레이션 전에 이미 실패한 이미지는 onError가 안 불리므로 붙는 순간 한 번 더 확인한다
      ref={(img) => {
        if (img?.complete && img.naturalWidth === 0) setFailedSrc(src);
      }}
      className="object-cover"
    />
  );
}
