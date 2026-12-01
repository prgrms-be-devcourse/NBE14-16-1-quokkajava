"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, type FormEvent } from "react";
import OrderNotice from "@/components/order/OrderNotice";
import { ApiError } from "@/lib/api/client";
import { createOrder } from "@/lib/api/order";
import { clearCart } from "@/lib/cart";
import { formatPrice } from "@/lib/format";
import { useCart } from "@/lib/useCart";

type Field = "email" | "address" | "zipcode";
type Form = Record<Field, string>;

// 백엔드 OrderCreateRequest와 같은 규칙 (서버가 최종 검사, 화면은 빠른 안내용)
function validate(form: Form): Partial<Record<Field, string>> {
  const errors: Partial<Record<Field, string>> = {};
  const email = form.email.trim();
  if (!email) errors.email = "이메일을 입력해 주세요.";
  else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) errors.email = "이메일 형식이 올바르지 않습니다.";
  else if (email.length > 100) errors.email = "이메일은 100자 이하로 입력해 주세요.";

  const address = form.address.trim();
  if (!address) errors.address = "주소를 입력해 주세요.";
  else if (address.length > 200) errors.address = "주소는 200자 이하로 입력해 주세요.";

  if (!/^\d{5}$/.test(form.zipcode.trim())) errors.zipcode = "우편번호는 숫자 5자리입니다.";
  return errors;
}

// 결제 페이지(주문 폼) (#68): 실제 결제 없이 "결제하기"를 누르면 바로 주문 접수 (#69)
export default function OrderPage() {
  const router = useRouter();
  const { items, totalPrice } = useCart();
  const [form, setForm] = useState<Form>({ email: "", address: "", zipcode: "" });
  const [errors, setErrors] = useState<Partial<Record<Field, string>>>({});
  const [serverError, setServerError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const [done, setDone] = useState(false); // 장바구니를 비운 뒤 "빈 장바구니" 화면이 깜빡이지 않게

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    if (!items || items.length === 0 || submitting) return;

    const found = validate(form);
    setErrors(found);
    setServerError(null);
    if (Object.keys(found).length > 0) return;

    setSubmitting(true);
    try {
      const order = await createOrder({
        email: form.email.trim(),
        address: form.address.trim(),
        zipcode: form.zipcode.trim(),
        items: items.map(({ productId, quantity }) => ({ productId, quantity })),
      });
      setDone(true);
      clearCart();
      router.push(`/order/complete?orderId=${order.orderId}&merged=${order.merged ?? false}`);
    } catch (err) {
      if (err instanceof ApiError) {
        // 입력값 오류(code 3)는 칸 아래에, 나머지(판매 중지 103, 없는 상품 201 등)는 위에 표시
        setErrors({
          email: err.fieldError("email"),
          address: err.fieldError("address"),
          zipcode: err.fieldError("zipcode"),
        });
        setServerError(err.message);
      } else {
        setServerError("주문하지 못했습니다. 잠시 후 다시 시도해 주세요.");
      }
      setSubmitting(false);
    }
  }

  function change(field: Field, value: string) {
    setForm((f) => ({ ...f, [field]: value }));
    setErrors((prev) => ({ ...prev, [field]: undefined }));
  }

  if (items === null || done) {
    return <div aria-busy="true" className="h-40 animate-pulse rounded-lg bg-zinc-100 dark:bg-zinc-900" />;
  }

  // 빈 장바구니면 결제 불가 (#70)
  if (items.length === 0) {
    return (
      <section className="flex flex-col items-center gap-4 py-16 text-center">
        <p className="text-zinc-500">장바구니가 비어 있어 결제할 수 없습니다.</p>
        <Link href="/" className="text-sm font-medium hover:underline">
          상품 보러 가기 →
        </Link>
      </section>
    );
  }

  return (
    <section className="flex flex-col gap-6">
      <Link href="/cart" className="text-sm text-zinc-500 hover:underline">
        ← 장바구니
      </Link>
      <h1 className="text-2xl font-semibold">주문서</h1>

      <OrderNotice />

      <div className="grid gap-8 md:grid-cols-[1fr_320px]">
        <form onSubmit={handleSubmit} noValidate className="flex flex-col gap-5">
          <h2 className="font-medium">배송 정보</h2>
          <Input
            label="이메일"
            type="email"
            autoComplete="email"
            placeholder="order@example.com"
            value={form.email}
            error={errors.email}
            onChange={(v) => change("email", v)}
            hint="주문 조회에 사용됩니다."
          />
          <Input
            label="주소"
            autoComplete="street-address"
            placeholder="서울시 강남구 테헤란로 1"
            value={form.address}
            error={errors.address}
            onChange={(v) => change("address", v)}
          />
          <Input
            label="우편번호"
            inputMode="numeric"
            autoComplete="postal-code"
            placeholder="06236"
            maxLength={5}
            value={form.zipcode}
            error={errors.zipcode}
            onChange={(v) => change("zipcode", v.replace(/\D/g, ""))}
          />

          {serverError && (
            <p role="alert" className="rounded-md bg-red-50 p-3 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
              {serverError}
            </p>
          )}

          <button
            type="submit"
            disabled={submitting}
            className="rounded-md bg-zinc-900 py-3 text-sm font-medium text-white hover:bg-zinc-700 disabled:opacity-50 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
          >
            {submitting ? "주문하는 중…" : `${formatPrice(totalPrice)} 결제하기`}
          </button>
        </form>

        <aside className="flex h-fit flex-col gap-3 rounded-lg bg-zinc-50 p-5 dark:bg-zinc-900">
          <h2 className="font-medium">주문 상품</h2>
          <ul className="flex flex-col gap-2 text-sm">
            {items.map((item) => (
              <li key={item.productId} className="flex justify-between gap-2">
                <span className="truncate">
                  {item.name} × {item.quantity}
                </span>
                <span className="shrink-0">{formatPrice(item.price * item.quantity)}</span>
              </li>
            ))}
          </ul>
          <div className="flex justify-between border-t border-zinc-200 pt-3 font-semibold dark:border-zinc-800">
            <span>합계</span>
            <span>{formatPrice(totalPrice)}</span>
          </div>
        </aside>
      </div>
    </section>
  );
}

type InputProps = {
  label: string;
  value: string;
  onChange: (value: string) => void;
  error?: string;
  hint?: string;
} & Omit<React.InputHTMLAttributes<HTMLInputElement>, "value" | "onChange">;

function Input({ label, value, onChange, error, hint, ...rest }: InputProps) {
  return (
    <label className="flex flex-col gap-1.5 text-sm">
      <span className="font-medium">{label}</span>
      <input
        {...rest}
        value={value}
        onChange={(e) => onChange(e.target.value)}
        aria-invalid={!!error}
        className={`rounded-md border bg-transparent px-3 py-2 outline-none focus:border-zinc-900 dark:focus:border-zinc-100 ${
          error ? "border-red-500" : "border-zinc-300 dark:border-zinc-700"
        }`}
      />
      {error ? (
        <span className="text-xs text-red-600 dark:text-red-400">{error}</span>
      ) : (
        hint && <span className="text-xs text-zinc-500">{hint}</span>
      )}
    </label>
  );
}
