// 상품 이미지 규칙 (업로드 라우트, 등록 폼, ProductImage, next.config.ts가 같이 쓴다)
//
// 이미지 주소를 받을지는 백엔드가 정한다 (@ImageUrl, application.yaml 의 app.image.allowed-url-prefixes).
// 프론트는 외부 이미지 허용 목록을 따로 갖지 않고, 백엔드가 저장해 준 주소를 이렇게 그리기만 한다.
//   - 우리 서버 경로(/images/..., /uploads/products/...) → next/image로 최적화
//   - https://... (백엔드 허용 목록을 통과한 외부 주소) → 최적화 없이 그대로 표시
//     (외부 저장소는 보통 자체적으로 크기 조절을 해 주므로 우리 서버가 다시 줄일 필요가 없다)

// 우리 주소로 쓰는 이미지 경로: 둘 다 백엔드 파일을 next.config.ts 의 rewrites로 넘겨받음
// (/images 는 기본 상품 이미지, /uploads/products 는 관리자 업로드 이미지)
// (next.config.ts 의 localPatterns도 이 값으로 만든다)
export const LOCAL_IMAGE_PREFIXES = ["/images/", "/uploads/products/"] as const;

export function isLocalImagePath(src: string): boolean {
  return LOCAL_IMAGE_PREFIXES.some((prefix) => src.startsWith(prefix));
}

export const MAX_IMAGE_BYTES = 5 * 1024 * 1024; // 5MB

// 허용하는 형식. SVG는 스크립트를 담을 수 있어서 받지 않는다
export const IMAGE_TYPES = {
  "image/png": "png",
  "image/jpeg": "jpg",
  "image/webp": "webp",
  "image/gif": "gif",
} as const;

export type ImageMimeType = keyof typeof IMAGE_TYPES;

export const ACCEPT_ATTR = Object.keys(IMAGE_TYPES).join(",");

export function isImageMimeType(type: string): type is ImageMimeType {
  return type in IMAGE_TYPES;
}

