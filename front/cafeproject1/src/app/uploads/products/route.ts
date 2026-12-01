import { randomUUID } from "node:crypto";
import { mkdir, writeFile } from "node:fs/promises";
import path from "node:path";
import {
  IMAGE_TYPES,
  MAX_IMAGE_BYTES,
  UPLOAD_URL_PREFIX,
  sniffImageType,
} from "@/lib/productImageFile";

// 업로드한 상품 이미지를 저장하는 폴더 (git에는 올리지 않음)
const UPLOAD_DIR = path.join(process.cwd(), "uploads", "products");

// POST /uploads/products  (multipart/form-data, 필드 이름 "file")
// 성공: 201 { url: "/uploads/products/<무작위 이름>.png" } → 이 url을 상품 imageUrl로 저장
// 실패: 400 { message }
export async function POST(request: Request) {
  let form: FormData;
  try {
    form = await request.formData();
  } catch {
    return fail("이미지 파일을 보내 주세요.");
  }

  const file = form.get("file");
  if (!(file instanceof File) || file.size === 0) {
    return fail("이미지 파일을 보내 주세요.");
  }
  if (file.size > MAX_IMAGE_BYTES) {
    return fail("이미지는 5MB 이하만 올릴 수 있습니다.");
  }

  const bytes = new Uint8Array(await file.arrayBuffer());
  const type = sniffImageType(bytes);
  if (!type) {
    return fail("PNG, JPG, WEBP, GIF 이미지만 올릴 수 있습니다.");
  }

  const name = `${randomUUID()}.${IMAGE_TYPES[type]}`;
  await mkdir(UPLOAD_DIR, { recursive: true });
  await writeFile(path.join(UPLOAD_DIR, name), bytes);

  return Response.json({ url: `${UPLOAD_URL_PREFIX}/${name}` }, { status: 201 });
}

function fail(message: string) {
  return Response.json({ message }, { status: 400 });
}
