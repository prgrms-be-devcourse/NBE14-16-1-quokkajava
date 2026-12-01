"use client";

import { useImperativeHandle, useRef, useState, type Ref } from "react";
import { ApiError } from "@/lib/api/client";
import { getAdminOrder } from "@/lib/api/adminOrder";
import { formatDateTime, formatPrice } from "@/lib/format";
import { ORDER_STATUS_LABEL, type Order } from "@/types/order";

export type OrderDetailDialogHandle = {
  open: (orderId: number) => void;
};

type Props = {
  ref: Ref<OrderDetailDialogHandle>;
};

// 목록 전체에 하나만 두고, 행(OrderRow)이 주문번호를 넘겨 연다
// 열 때마다 단건 조회 API로 최신 주문을 불러온다
// 네이티브 <dialog>라 배경 막기, Esc 닫기, 포커스 가두기를 브라우저가 처리한다
export default function OrderDetailDialog({ ref }: Props) {
  const dialogRef = useRef<HTMLDialogElement>(null);
  // 응답이 늦게 온 이전 주문이 새로 연 주문을 덮어쓰지 않게, 마지막으로 연 주문만 반영한다
  const latestRequest = useRef(0);
  const [orderId, setOrderId] = useState<number | null>(null);
  const [order, setOrder] = useState<Order | null>(null);
  const [error, setError] = useState<string | null>(null);

  async function open(id: number) {
    const request = ++latestRequest.current;
    setOrderId(id);
    setOrder(null);
    setError(null);
    dialogRef.current?.showModal();
    try {
      const result = await getAdminOrder(id);
      if (request === latestRequest.current) setOrder(result);
    } catch (e) {
      if (request !== latestRequest.current) return;
      setError(e instanceof ApiError ? e.message : "주문을 불러오지 못했습니다.");
    }
  }

  function close() {
    dialogRef.current?.close();
  }

  useImperativeHandle(ref, () => ({ open }));

  return (
    <dialog
      ref={dialogRef}
      aria-labelledby="order-detail-title"
      // 배경(dialog 바깥 영역)을 누르면 닫는다
      onClick={(e) => e.target === e.currentTarget && close()}
    >
      <h2 id="order-detail-title">{orderId}번 주문</h2>

      {error ? (
        <p role="alert">{error}</p>
      ) : !order ? (
        <p>불러오는 중...</p>
      ) : (
        <>
          <dl>
            <dt>상태</dt>
            <dd>{ORDER_STATUS_LABEL[order.status]}</dd>
            <dt>이메일</dt>
            <dd>{order.email}</dd>
            <dt>주소</dt>
            <dd>
              {order.address} ({order.zipcode})
            </dd>
            <dt>배송일</dt>
            <dd>{order.deliveryDate}</dd>
            <dt>주문시각</dt>
            <dd>{formatDateTime(order.createdAt)}</dd>
            <dt>최근 변경</dt>
            <dd>{formatDateTime(order.updatedAt)}</dd>
          </dl>

          <table>
            <thead>
              <tr>
                <th>상품</th>
                <th>수량</th>
                <th>단가</th>
                <th>금액</th>
              </tr>
            </thead>
            <tbody>
              {order.items.map((item) => (
                <tr key={item.orderItemId}>
                  <td>{item.productName}</td>
                  <td>{item.quantity}</td>
                  <td>{formatPrice(item.unitPrice)}</td>
                  <td>{formatPrice(item.unitPrice * item.quantity)}</td>
                </tr>
              ))}
            </tbody>
            <tfoot>
              <tr>
                <th colSpan={3}>총액</th>
                <td>{formatPrice(order.totalPrice)}</td>
              </tr>
            </tfoot>
          </table>
        </>
      )}

      <button type="button" onClick={close}>
        닫기
      </button>
    </dialog>
  );
}
