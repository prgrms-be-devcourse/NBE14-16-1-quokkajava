"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState } from "react";
import { API_BASE_URL } from "@/lib/api/client";
import { formatPrice } from "@/lib/format";

// 백엔드 OrderCreatedEvent (#204)와 같은 모양
type OrderCreatedAlert = {
  orderId: number;
  email: string;
  address: string;
  totalPrice: number;
  deliveryDate: string;
  merged: boolean;
};

type Toast = OrderCreatedAlert & { key: number };

const STREAM_URL = `${API_BASE_URL}/api/admin/notifications/stream`;
const EVENT_NAME = "order-created"; // 백엔드 AdminOrderNotificationListener.EVENT_NAME과 같아야 한다
const TOAST_MS = 8000;
const REFRESH_MS = 1000; // 주문이 몰려도 목록 새로 불러오기는 1초에 한 번만

// 관리자 실시간 주문 알림 (#209): 새 주문이 생기면 새로고침 없이 오른쪽 아래에 팝업
export default function OrderAlert() {
  const [toasts, setToasts] = useState<Toast[]>([]);
  const [connected, setConnected] = useState(false);
  const router = useRouter();

  useEffect(() => {
    const es = new EventSource(STREAM_URL);

    // 보고 있는 관리자 화면(주문 목록 등)을 최신으로: 서버 컴포넌트만 다시 불러온다 (스크롤·모달·SSE 연결 유지)
    // 1초 안에 여러 건이 오면 한 번으로 묶는다
    let refreshTimer: ReturnType<typeof setTimeout> | null = null;
    const scheduleRefresh = () => {
      if (refreshTimer) return;
      refreshTimer = setTimeout(() => {
        refreshTimer = null;
        router.refresh();
      }, REFRESH_MS);
    };

    es.onopen = () => setConnected(true);
    es.onerror = () => setConnected(false); // 끊기면 EventSource가 알아서 다시 연결한다

    es.addEventListener(EVENT_NAME, (e) => {
      const alert = JSON.parse((e as MessageEvent<string>).data) as OrderCreatedAlert;
      const key = Date.now() + Math.random();
      setToasts((prev) => [...prev, { ...alert, key }]);
      setTimeout(() => dismiss(key), TOAST_MS);
      scheduleRefresh();
    });

    return () => {
      es.close(); // 관리자 화면을 떠나면 연결 끊기
      if (refreshTimer) clearTimeout(refreshTimer);
    };
  }, [router]);

  function dismiss(key: number) {
    setToasts((prev) => prev.filter((t) => t.key !== key));
  }

  return (
    <div className="fixed bottom-4 right-4 z-50 flex w-80 flex-col gap-2">
      <div aria-live="polite" className="flex flex-col gap-2">
        {toasts.map((t) => (
          <div
            key={t.key}
            role="status"
            className="flex items-start gap-3 rounded-lg border border-zinc-200 bg-white p-4 shadow-lg dark:border-zinc-800 dark:bg-zinc-900"
          >
            <Link href="/admin/orders" className="flex min-w-0 flex-1 flex-col gap-1 text-sm">
              <span className="font-semibold">
                {t.merged ? "🔁 기존 주문에 합쳐짐" : "🛒 새 주문"} #{t.orderId}
              </span>
              <span className="truncate text-zinc-500">{t.email}</span>
              <span>
                {formatPrice(t.totalPrice)} · {t.deliveryDate} 배송
              </span>
            </Link>
            <button
              type="button"
              onClick={() => dismiss(t.key)}
              aria-label="알림 닫기"
              className="text-zinc-400 hover:text-zinc-700 dark:hover:text-zinc-200"
            >
              ✕
            </button>
          </div>
        ))}
      </div>

      <p className="self-end rounded-full bg-zinc-100 px-3 py-1 text-xs text-zinc-500 dark:bg-zinc-800">
        {connected ? "🟢 실시간 알림 연결됨" : "🟡 알림 서버에 다시 연결 중…"}
      </p>
    </div>
  );
}
