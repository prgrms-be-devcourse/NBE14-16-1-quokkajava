import type { NextConfig } from "next";
import { LOCAL_IMAGE_PREFIXES } from "./src/lib/productImageFile";

// 백엔드 주소 (src/lib/api/client.ts 와 같은 환경변수·기본값)
const API_BASE_URL = process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

const nextConfig: NextConfig = {
  /* config options here */
  cacheComponents: true,
  partialPrefetching: true,
  reactCompiler: true,
  images: {
    // next/image가 최적화해도 되는 우리 서버의 이미지 경로 (그 밖의 경로는 400)
    // search: "" → 쿼리 문자열이 붙은 주소는 받지 않는다
    localPatterns: LOCAL_IMAGE_PREFIXES.map((prefix) => ({ pathname: `${prefix}**`, search: "" })),
    // 외부 이미지는 여기에 등록하지 않는다 (최적화하지 않고 그대로 표시).
    // 어떤 외부 주소를 받을지는 백엔드 application.yaml 의 app.image.allowed-url-prefixes 한 곳에서만 관리한다.
    remotePatterns: [],
  },
  // 상품 이미지는 모두 백엔드가 내려준다 (#188, 이미지 서버가 생기기 전까지)
  // - /uploads/products/... : 관리자가 업로드한 이미지
  // - /images/...           : 기본 상품 이미지 (백엔드 src/main/resources/images/)
  // 화면에서는 우리 주소처럼 쓰고, 실제 파일은 백엔드에서 받아 온다
  // → DB에 저장된 경로와 next/image 최적화를 그대로 쓸 수 있다
  async rewrites() {
    return [
      {
        source: "/images/:path*",
        destination: `${API_BASE_URL}/images/:path*`,
      },
      {
        source: "/uploads/products/:path*",
        destination: `${API_BASE_URL}/uploads/products/:path*`,
      },
    ];
  },
  turbopack: {
    rules: {
      "*.css": {
        loaders: ["@tailwindcss/turbopack"],
        as: "*.css",
      },
    },
  },
};

export default nextConfig;
