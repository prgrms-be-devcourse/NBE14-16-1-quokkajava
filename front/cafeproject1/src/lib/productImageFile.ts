// 상품 이미지 업로드 파일 규칙 (업로드 라우트와 등록 폼이 같이 쓴다)

export const UPLOAD_URL_PREFIX = "/uploads/products";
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

// 업로드 파일 이름: 서버가 만든 무작위 이름 + 확장자만 허용 (경로 조작 방지)
export const UPLOAD_FILE_NAME = /^[a-f0-9-]{36}\.(png|jpg|webp|gif)$/;

export const CONTENT_TYPE_BY_EXT: Record<string, ImageMimeType> = {
  png: "image/png",
  jpg: "image/jpeg",
  webp: "image/webp",
  gif: "image/gif",
};

// 파일 앞부분(매직 넘버)으로 실제 이미지 형식을 확인한다. 확장자·MIME만 믿지 않기 위함
export function sniffImageType(bytes: Uint8Array): ImageMimeType | null {
  const starts = (sig: number[], offset = 0) => sig.every((b, i) => bytes[offset + i] === b);
  if (starts([0x89, 0x50, 0x4e, 0x47, 0x0d, 0x0a, 0x1a, 0x0a])) return "image/png";
  if (starts([0xff, 0xd8, 0xff])) return "image/jpeg";
  if (starts([0x47, 0x49, 0x46, 0x38])) return "image/gif";
  if (starts([0x52, 0x49, 0x46, 0x46]) && starts([0x57, 0x45, 0x42, 0x50], 8)) return "image/webp";
  return null;
}
