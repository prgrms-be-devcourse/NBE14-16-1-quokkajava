import { API_BASE_URL } from "@/lib/api/client";
import { ACCEPT_ATTR, MAX_IMAGE_BYTES, isImageMimeType } from "@/lib/productImageFile";
import type { RsData } from "@/types/rsData";

export { ACCEPT_ATTR };

const IMAGES_API = `${API_BASE_URL}/api/admin/products/images`;

// 파일을 고를 때 미리 걸러 주는 검사 (최종 판단은 백엔드). 문제가 없으면 null
export function checkImageFile(file: File): string | null {
  if (!isImageMimeType(file.type)) return "PNG, JPG, WEBP, GIF 이미지만 올릴 수 있습니다.";
  if (file.size > MAX_IMAGE_BYTES) return "이미지는 5MB 이하만 올릴 수 있습니다.";
  return null;
}

// 상품 이미지 파일을 백엔드(POST /api/admin/products/images)에 올리고, 상품 imageUrl로 쓸 경로를 돌려준다
// 예: "/uploads/products/3f2a...png" → 화면에서는 next.config.ts 의 rewrites로 백엔드 파일을 받아 온다
// 등록 폼은 [등록]/[수정]을 누를 때만 부른다 (고르기만 한 파일이 서버에 남지 않게)
export async function uploadProductImage(file: File): Promise<string> {
  const problem = checkImageFile(file);
  if (problem) throw new Error(problem);

  const body = new FormData();
  body.append("file", file);

  let res: Response;
  try {
    res = await fetch(IMAGES_API, { method: "POST", body });
  } catch {
    throw new Error("이미지를 올리지 못했습니다. 서버에 연결할 수 있는지 확인하세요.");
  }

  const json = (await res.json().catch(() => null)) as RsData<{ url: string }> | null;
  if (!res.ok || !json?.data?.url) {
    throw new Error(json?.message ?? "이미지를 올리지 못했습니다.");
  }
  return json.data.url;
}

// 업로드는 됐는데 상품 저장이 실패했을 때 방금 올린 파일을 지운다 (정리용이라 실패해도 무시)
export async function deleteUploadedImage(url: string): Promise<void> {
  const name = url.slice(url.lastIndexOf("/") + 1);
  try {
    await fetch(`${IMAGES_API}/${encodeURIComponent(name)}`, { method: "DELETE" });
  } catch {
    // 지우지 못해도 상품 저장 결과에는 영향이 없다
  }
}
