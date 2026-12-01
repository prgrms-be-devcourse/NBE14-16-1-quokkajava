import { ACCEPT_ATTR, MAX_IMAGE_BYTES, UPLOAD_URL_PREFIX, isImageMimeType } from "@/lib/productImageFile";

export { ACCEPT_ATTR };

// 상품 이미지 파일을 프론트 서버(/uploads/products)에 올리고, 상품 imageUrl로 쓸 경로를 돌려준다
// 백엔드가 아니라 Next 서버에 저장하므로 상대 주소로 호출한다
export async function uploadProductImage(file: File): Promise<string> {
  if (!isImageMimeType(file.type)) {
    throw new Error("PNG, JPG, WEBP, GIF 이미지만 올릴 수 있습니다.");
  }
  if (file.size > MAX_IMAGE_BYTES) {
    throw new Error("이미지는 5MB 이하만 올릴 수 있습니다.");
  }

  const body = new FormData();
  body.append("file", file);

  let res: Response;
  try {
    res = await fetch(UPLOAD_URL_PREFIX, { method: "POST", body });
  } catch {
    throw new Error("이미지를 올리지 못했습니다. 네트워크를 확인하세요.");
  }

  const json = (await res.json().catch(() => null)) as { url?: string; message?: string } | null;
  if (!res.ok || !json?.url) {
    throw new Error(json?.message ?? "이미지를 올리지 못했습니다.");
  }
  return json.url;
}
