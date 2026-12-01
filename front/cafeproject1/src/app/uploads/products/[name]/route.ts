import { readFile } from "node:fs/promises";
import path from "node:path";
import { CONTENT_TYPE_BY_EXT, UPLOAD_FILE_NAME } from "@/lib/productImageFile";

const UPLOAD_DIR = path.join(process.cwd(), "uploads", "products");

// GET /uploads/products/<이름>  업로드한 상품 이미지를 돌려준다
export async function GET(_request: Request, ctx: RouteContext<"/uploads/products/[name]">) {
  const { name } = await ctx.params;
  if (!UPLOAD_FILE_NAME.test(name)) {
    return new Response("Not Found", { status: 404 });
  }

  let data: Buffer;
  try {
    data = await readFile(path.join(UPLOAD_DIR, name));
  } catch {
    return new Response("Not Found", { status: 404 });
  }

  const ext = name.slice(name.lastIndexOf(".") + 1);
  return new Response(new Uint8Array(data), {
    headers: {
      "Content-Type": CONTENT_TYPE_BY_EXT[ext],
      // 이름이 무작위라 같은 이름의 내용이 바뀌지 않는다 → 오래 캐시해도 된다
      "Cache-Control": "public, max-age=31536000, immutable",
      "X-Content-Type-Options": "nosniff",
    },
  });
}
