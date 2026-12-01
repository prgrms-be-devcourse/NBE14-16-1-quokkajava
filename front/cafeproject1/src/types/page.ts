// 목록 API의 공용 페이지 응답 (백엔드 global/rsData/PageDto, #206 형식)
// page는 0부터 센다. 화면 주소(?page=1)는 1부터 쓰고 API를 부를 때 1을 뺀다
export type PageDto<T> = {
  content: T[];
  page: number;
  size: number;
  totalElements: number;
  totalPages: number;
};
