// 결제 페이지 안내 문구 (#80)
// 실제 배송일은 서버(DeliveryPolicy, 한국 시간 14시 기준)가 정한다 → 화면에서 날짜를 계산하지 않는다
export default function OrderNotice() {
  return (
    <div
      role="note"
      className="flex flex-col gap-1 rounded-md border border-amber-200 bg-amber-50 p-4 text-sm text-amber-900 dark:border-amber-900 dark:bg-amber-950 dark:text-amber-200"
    >
      <p className="font-medium">당일 오후 2시 이후의 주문 건은 다음 날 배송이 시작됩니다.</p>
      <p className="text-xs opacity-80">
        같은 날 같은 이메일·주소로 다시 주문하면 아직 준비 전인 주문에 합쳐서 함께 보내 드립니다.
      </p>
    </div>
  );
}
