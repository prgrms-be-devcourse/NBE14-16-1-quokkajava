import type { FieldErrorDetail, RsData } from "@/types/rsData";

export const API_BASE_URL =
  process.env.NEXT_PUBLIC_API_BASE_URL ?? "http://localhost:8080";

// 백엔드 에러 응답(RsData.fail)을 화면에서 쓰기 좋게 바꾼 에러
export class ApiError extends Error {
  readonly status: number;
  readonly code: string | undefined;
  readonly fieldErrors: FieldErrorDetail[];

  constructor(
    status: number,
    message: string,
    code?: string,
    fieldErrors: FieldErrorDetail[] = [],
  ) {
    super(message);
    this.name = "ApiError";
    this.status = status;
    this.code = code;
    this.fieldErrors = fieldErrors;
  }

  // 특정 입력칸의 사유만 뽑기 (폼 에러 표시용)
  fieldError(field: string): string | undefined {
    return this.fieldErrors.find((e) => e.field === field)?.reason;
  }
}

type Method = "GET" | "POST" | "PUT" | "PATCH" | "DELETE";

async function request<T>(method: Method, path: string, body?: unknown): Promise<T> {
  let res: Response;
  try {
    res = await fetch(`${API_BASE_URL}${path}`, {
      method,
      headers: body === undefined ? undefined : { "Content-Type": "application/json" },
      body: body === undefined ? undefined : JSON.stringify(body),
      cache: "no-store",
    });
  } catch {
    throw new ApiError(0, "서버에 연결할 수 없습니다. 백엔드가 실행 중인지 확인하세요.");
  }

  const json: unknown = await res.json().catch(() => null);

  if (!res.ok) {
    const rs = json as Partial<RsData<unknown>> | null;
    const fieldErrors = Array.isArray(rs?.data) ? (rs.data as FieldErrorDetail[]) : [];
    throw new ApiError(
      res.status,
      rs?.message ?? `요청에 실패했습니다. (${res.status})`,
      rs?.code,
      fieldErrors,
    );
  }

  return json as T;
}

// GET은 DTO를 그대로 받는다 (팀 규칙)
export function apiGet<T>(path: string): Promise<T> {
  return request<T>("GET", path);
}

// POST/PUT/PATCH는 RsData로 감싸서 온다
export function apiPost<T>(path: string, body: unknown): Promise<RsData<T>> {
  return request<RsData<T>>("POST", path, body);
}

export function apiPut<T>(path: string, body: unknown): Promise<RsData<T>> {
  return request<RsData<T>>("PUT", path, body);
}

export function apiPatch<T>(path: string, body: unknown): Promise<RsData<T>> {
  return request<RsData<T>>("PATCH", path, body);
}
