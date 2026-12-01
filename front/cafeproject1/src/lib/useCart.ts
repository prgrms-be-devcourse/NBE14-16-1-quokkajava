"use client";

import { useMemo, useSyncExternalStore } from "react";
import { CART_CHANGE_EVENT, CART_STORAGE_KEY, type CartItem } from "@/lib/cart";

function parseCart(raw: string): CartItem[] {
  try {
    const parsed: unknown = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? (parsed as CartItem[]) : [];
  } catch {
    return [];
  }
}

// localStorage(React 바깥 저장소)를 구독: 이 탭의 변경 + 다른 탭의 변경
function subscribe(onChange: () => void) {
  const onStorage = (e: StorageEvent) => {
    if (e.key === CART_STORAGE_KEY) onChange();
  };
  window.addEventListener(CART_CHANGE_EVENT, onChange);
  window.addEventListener("storage", onStorage);
  return () => {
    window.removeEventListener(CART_CHANGE_EVENT, onChange);
    window.removeEventListener("storage", onStorage);
  };
}

// 문자열을 스냅샷으로 쓴다: 값이 같으면 같은 문자열 → 불필요한 다시 그리기 없음
const getSnapshot = () => localStorage.getItem(CART_STORAGE_KEY) ?? "";
const getServerSnapshot = () => null; // 서버엔 localStorage가 없음 → "불러오는 중"

// 장바구니 목록과 총액. items가 null이면 아직 브라우저에서 읽기 전
export function useCart(): { items: CartItem[] | null; totalPrice: number; totalQuantity: number } {
  const raw = useSyncExternalStore(subscribe, getSnapshot, getServerSnapshot);

  // getCart()로 다시 읽지 않고 구독한 raw를 직접 파싱 → 결과가 raw에만 의존 (React Compiler 메모이제이션과 맞음)
  return useMemo(() => {
    if (raw === null) return { items: null, totalPrice: 0, totalQuantity: 0 };
    const items = parseCart(raw);
    return {
      items,
      totalPrice: items.reduce((sum, c) => sum + c.price * c.quantity, 0),
      totalQuantity: items.reduce((sum, c) => sum + c.quantity, 0),
    };
  }, [raw]);
}
