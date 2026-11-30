// 백엔드 com.cafeproject.global.rsData.RsData 와 같은 모양
// POST/PUT/PATCH 응답과 모든 에러 응답이 이 형식이다. (GET은 DTO를 그대로 받는다)
export type RsData<T = undefined> = {
  statusCode: number;
  code?: string; // 에러일 때만 옴 (예: "3", "201")
  message: string;
  data?: T; // null이면 응답에서 빠진다 (@JsonInclude NON_NULL)
};

// 검증 실패(400, code "3") 때 data에 담기는 필드별 사유
export type FieldErrorDetail = {
  field: string;
  reason: string;
};
