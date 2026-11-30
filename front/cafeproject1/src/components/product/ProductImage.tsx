"use client";

import { useState } from "react";

type Props = {
  src: string | null;
  alt: string;
  fallbackText?: string;
  fallbackClassName?: string;
};

// 상품 이미지. URL이 없거나 불러오지 못하면 대체 문구를 보여준다
// (관리자가 넣는 임의의 외부 URL이라 next/image 대신 img를 쓴다)
export default function ProductImage({
  src,
  alt,
  fallbackText = "이미지 없음",
  fallbackClassName = "text-sm",
}: Props) {
  const [failedSrc, setFailedSrc] = useState<string | null>(null);

  if (!src || failedSrc === src) {
    return <span className={`text-zinc-400 ${fallbackClassName}`}>{fallbackText}</span>;
  }

  return (
    // eslint-disable-next-line @next/next/no-img-element
    <img
      src={src}
      alt={alt}
      onError={() => setFailedSrc(src)}
      // 하이드레이션 전에 이미 실패한 이미지는 onError가 안 불리므로 붙는 순간 한 번 더 확인한다
      ref={(img) => {
        if (img?.complete && img.naturalWidth === 0) setFailedSrc(src);
      }}
      className="h-full w-full object-cover"
    />
  );
}
