// 장바구니 저장 모듈 (#11 설계: DB가 아니라 브라우저 localStorage에 저장)
// 브라우저에서만 동작한다 → 클라이언트 컴포넌트에서만 호출할 것

export const CART_STORAGE_KEY = "cart";
export const MAX_QUANTITY = 999; // 백엔드 OrderItem.MAX_QUANTITY와 같은 값

// 장바구니 한 줄. 주문할 때는 productId, quantity만 POST /api/orders의 items로 보낸다
// name, price, imageUrl은 장바구니 화면 표시용 (담을 때 값이라 실제 주문 금액은 서버가 다시 계산한다)
export type CartItem = {
  productId: number;
  name: string;
  price: number;
  imageUrl: string | null;
  quantity: number;
};

export function getCart(): CartItem[] {
  try {
    const raw = localStorage.getItem(CART_STORAGE_KEY);
    const parsed: unknown = raw ? JSON.parse(raw) : [];
    return Array.isArray(parsed) ? (parsed as CartItem[]) : [];
  } catch {
    return [];
  }
}

// 같은 탭에서 장바구니가 바뀌면 알리는 이벤트 (다른 탭은 브라우저가 "storage" 이벤트로 알려 준다)
export const CART_CHANGE_EVENT = "cart-change";

export function saveCart(items: CartItem[]): void {
  localStorage.setItem(CART_STORAGE_KEY, JSON.stringify(items));
  window.dispatchEvent(new Event(CART_CHANGE_EVENT));
}

// 수량 변경 (#67): 1~999로 맞추고, 0 이하면 뺀다
export function updateQuantity(productId: number, quantity: number): CartItem[] {
  if (quantity <= 0) return removeFromCart(productId);
  const next = getCart().map((c) =>
    c.productId === productId ? { ...c, quantity: Math.min(Math.trunc(quantity), MAX_QUANTITY) } : c,
  );
  saveCart(next);
  return next;
}

// 빼기 (#67)
export function removeFromCart(productId: number): CartItem[] {
  const next = getCart().filter((c) => c.productId !== productId);
  saveCart(next);
  return next;
}

// 담기: 이미 있는 상품이면 수량을 더한다 (최대 999개)
export function addToCart(item: Omit<CartItem, "quantity">, quantity: number): CartItem[] {
  const cart = getCart();
  const existing = cart.find((c) => c.productId === item.productId);
  const next = existing
    ? cart.map((c) =>
        c.productId === item.productId
          ? { ...c, ...item, quantity: Math.min(c.quantity + quantity, MAX_QUANTITY) }
          : c,
      )
    : [...cart, { ...item, quantity: Math.min(quantity, MAX_QUANTITY) }];
  saveCart(next);
  return next;
}

export function clearCart(): void {
  localStorage.removeItem(CART_STORAGE_KEY);
  window.dispatchEvent(new Event(CART_CHANGE_EVENT));
}
