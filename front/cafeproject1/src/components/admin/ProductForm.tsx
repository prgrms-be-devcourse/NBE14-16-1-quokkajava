"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { ApiError } from "@/lib/api/client";
import { createProduct, modifyProduct } from "@/lib/api/product";
import { ACCEPT_ATTR, uploadProductImage } from "@/lib/api/upload";
import ProductImage from "@/components/product/ProductImage";
import type { AdminProduct, ProductCreateRequest } from "@/types/product";

// 입력칸 이름 = 백엔드 요청 필드 이름 (서버 검증 에러의 field와 그대로 맞물린다)
type FieldName = "name" | "origin" | "description" | "imageUrl" | "price";
type FieldErrors = Partial<Record<FieldName, string>>;

type Values = {
  name: string;
  origin: string;
  description: string;
  imageUrl: string;
  price: string; // input 값 그대로 보관, 보낼 때 숫자로 바꾼다
  onSale: boolean;
};

const MAX_TEXT = 255;
const MAX_PRICE = 2_147_483_647; // 백엔드 Integer 최댓값

// 백엔드 ProductValidationMessage와 같은 문구
const MESSAGES = {
  NAME_REQUIRED: "상품명은 필수입니다.",
  ORIGIN_SIZE: "원산지는 255자 이하여야 합니다.",
  DESCRIPTION_SIZE: "설명은 255자 이하여야 합니다.",
  IMAGE_URL_INVALID: "http(s) 주소 또는 /images/, /uploads/products/로 시작하는 경로여야 합니다.",
  IMAGE_URL_SIZE: "이미지 주소는 255자 이하여야 합니다.",
  PRICE_REQUIRED: "가격은 필수입니다.",
  PRICE_POSITIVE_OR_ZERO: "가격은 0 이상이어야 합니다.",
  PRICE_INTEGER: "가격은 정수로 입력해야 합니다.",
  PRICE_TOO_LARGE: "가격이 너무 큽니다.",
  // 백엔드 수정 API는 빈 값을 URL 형식 오류로 거절해서, 한 번 넣은 이미지를 지울 수 없다
  IMAGE_URL_CANNOT_CLEAR: "이미지 URL은 비울 수 없습니다. 다른 URL로만 바꿀 수 있습니다.",
};

// 백엔드 ProductValidationMessage.IMAGE_URL_REGEXP와 같은 규칙
// http(s)://호스트... 또는 /images/..., /uploads/products/... (경로 조각은 영문·숫자·_·-로 시작)
const IMAGE_URL_PATTERN =
  /^(https?:\/\/[^\s/]+\S*|\/(images|uploads\/products)(\/[A-Za-z0-9_-][A-Za-z0-9._-]*)+)$/;

function toValues(product?: AdminProduct): Values {
  return {
    name: product?.name ?? "",
    origin: product?.origin ?? "",
    description: product?.description ?? "",
    imageUrl: product?.imageUrl ?? "",
    price: product ? String(product.price) : "",
    onSale: product?.onSale ?? true,
  };
}

function validate(v: Values, initial: Values, isEdit: boolean): FieldErrors {
  const errors: FieldErrors = {};

  if (v.name.trim() === "") errors.name = MESSAGES.NAME_REQUIRED;
  if (v.origin.length > MAX_TEXT) errors.origin = MESSAGES.ORIGIN_SIZE;
  if (v.description.length > MAX_TEXT) errors.description = MESSAGES.DESCRIPTION_SIZE;

  const url = v.imageUrl.trim();
  if (url !== "") {
    if (!IMAGE_URL_PATTERN.test(url)) errors.imageUrl = MESSAGES.IMAGE_URL_INVALID;
    else if (url.length > MAX_TEXT) errors.imageUrl = MESSAGES.IMAGE_URL_SIZE;
  } else if (isEdit && initial.imageUrl !== "") {
    errors.imageUrl = MESSAGES.IMAGE_URL_CANNOT_CLEAR;
  }

  if (v.price.trim() === "") {
    errors.price = MESSAGES.PRICE_REQUIRED;
  } else {
    const price = Number(v.price);
    if (!Number.isInteger(price)) errors.price = MESSAGES.PRICE_INTEGER;
    else if (price < 0) errors.price = MESSAGES.PRICE_POSITIVE_OR_ZERO;
    else if (price > MAX_PRICE) errors.price = MESSAGES.PRICE_TOO_LARGE;
  }

  return errors;
}

// 등록 요청: 빈 선택 항목은 보내지 않는다
function toCreateRequest(v: Values): ProductCreateRequest {
  const optional = (s: string) => (s.trim() === "" ? undefined : s.trim());
  return {
    name: v.name.trim(),
    price: Number(v.price),
    origin: optional(v.origin),
    description: optional(v.description),
    imageUrl: optional(v.imageUrl),
    onSale: v.onSale,
  };
}

// 수정 요청: 처음 값과 달라진 필드만 보낸다 (안 보낸 필드는 백엔드가 기존 값 유지)
function toModifyRequest(before: Values, after: Values): Partial<ProductCreateRequest> {
  const body: Partial<ProductCreateRequest> = {};
  if (after.name.trim() !== before.name) body.name = after.name.trim();
  if (after.origin.trim() !== before.origin) body.origin = after.origin.trim();
  if (after.description.trim() !== before.description) body.description = after.description.trim();
  if (after.imageUrl.trim() !== before.imageUrl) body.imageUrl = after.imageUrl.trim();
  if (Number(after.price) !== Number(before.price)) body.price = Number(after.price);
  if (after.onSale !== before.onSale) body.onSale = after.onSale;
  return body;
}

type Props = {
  // 있으면 수정, 없으면 등록
  product?: AdminProduct;
};

export default function ProductForm({ product }: Props) {
  const router = useRouter();
  const isEdit = product !== undefined;
  const [initial] = useState(() => toValues(product));
  const [values, setValues] = useState(initial);
  const [errors, setErrors] = useState<FieldErrors>({});
  const [formError, setFormError] = useState<string | null>(null);
  const [pending, startTransition] = useTransition();
  const [uploading, setUploading] = useState(false);

  // 입력한 이미지 주소가 올바를 때만 미리보기
  const trimmedImageUrl = values.imageUrl.trim();
  const previewSrc = IMAGE_URL_PATTERN.test(trimmedImageUrl) ? trimmedImageUrl : null;

  function set<K extends keyof Values>(key: K, value: Values[K]) {
    setValues((prev) => ({ ...prev, [key]: value }));
    if (key in errors) setErrors((prev) => ({ ...prev, [key]: undefined }));
  }

  // 파일을 고르면 바로 올리고, 돌려받은 경로(/uploads/products/...)를 이미지 주소에 넣는다
  async function handleFile(e: React.ChangeEvent<HTMLInputElement>) {
    const input = e.currentTarget;
    const file = input.files?.[0];
    if (!file) return;
    setUploading(true);
    setErrors((prev) => ({ ...prev, imageUrl: undefined }));
    try {
      set("imageUrl", await uploadProductImage(file));
    } catch (err) {
      setErrors((prev) => ({
        ...prev,
        imageUrl: err instanceof Error ? err.message : "이미지를 올리지 못했습니다.",
      }));
    } finally {
      setUploading(false);
      input.value = ""; // 같은 파일을 다시 골라도 onChange가 불리도록
    }
  }

  function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    if (uploading) return;
    setFormError(null);

    const clientErrors = validate(values, initial, isEdit);
    setErrors(clientErrors);
    if (Object.keys(clientErrors).length > 0) return;

    startTransition(async () => {
      try {
        if (isEdit) {
          const body = toModifyRequest(initial, values);
          if (Object.keys(body).length === 0) {
            setFormError("바뀐 내용이 없습니다.");
            return;
          }
          await modifyProduct(product.id, body);
          router.push(`/admin/products?updated=${product.id}`);
        } else {
          const rs = await createProduct(toCreateRequest(values));
          router.push(`/admin/products?created=${rs.data?.id ?? ""}`);
        }
        router.refresh();
      } catch (err) {
        if (err instanceof ApiError) {
          // 서버 검증 에러는 해당 입력칸 아래에 보여준다
          const serverErrors: FieldErrors = {};
          for (const fe of err.fieldErrors) {
            serverErrors[fe.field as FieldName] = fe.reason;
          }
          setErrors(serverErrors);
          setFormError(err.message);
        } else {
          setFormError("저장하지 못했습니다.");
        }
      }
    });
  }

  return (
    <form onSubmit={handleSubmit} noValidate className="flex max-w-xl flex-col gap-5">
      {formError && (
        <p role="alert" className="rounded-md bg-red-50 p-3 text-sm text-red-700 dark:bg-red-950 dark:text-red-300">
          {formError}
        </p>
      )}

      <Field label="상품명" required error={errors.name} htmlFor="name">
        <input
          id="name"
          value={values.name}
          onChange={(e) => set("name", e.target.value)}
          className={inputClass(errors.name)}
          aria-invalid={!!errors.name}
        />
      </Field>

      <Field label="가격(원)" required error={errors.price} htmlFor="price">
        <input
          id="price"
          type="number"
          inputMode="numeric"
          min={0}
          step={1}
          value={values.price}
          onChange={(e) => set("price", e.target.value)}
          className={inputClass(errors.price)}
          aria-invalid={!!errors.price}
        />
      </Field>

      <Field label="원산지" error={errors.origin} htmlFor="origin" count={values.origin.length}>
        <input
          id="origin"
          value={values.origin}
          onChange={(e) => set("origin", e.target.value)}
          className={inputClass(errors.origin)}
          aria-invalid={!!errors.origin}
        />
      </Field>

      <Field label="설명" error={errors.description} htmlFor="description" count={values.description.length}>
        <textarea
          id="description"
          rows={4}
          value={values.description}
          onChange={(e) => set("description", e.target.value)}
          className={inputClass(errors.description)}
          aria-invalid={!!errors.description}
        />
      </Field>

      <Field label="이미지" error={errors.imageUrl} htmlFor="imageFile">
        <div className="flex items-center gap-4">
          <div className="flex h-24 w-24 shrink-0 items-center justify-center overflow-hidden rounded-md border border-zinc-200 bg-zinc-100 dark:border-zinc-800 dark:bg-zinc-900">
            <ProductImage
              src={previewSrc}
              alt="상품 이미지 미리보기"
              fallbackText="미리보기 없음"
              fallbackClassName="text-xs text-center"
            />
          </div>
          <div className="flex flex-col gap-1.5">
            <label
              htmlFor="imageFile"
              aria-disabled={uploading}
              className={`w-fit cursor-pointer rounded-md border border-zinc-300 px-4 py-2 text-sm hover:bg-zinc-100 focus-within:ring-2 focus-within:ring-zinc-300 dark:border-zinc-700 dark:hover:bg-zinc-900 ${uploading ? "pointer-events-none opacity-50" : ""}`}
            >
              {uploading ? "올리는 중…" : values.imageUrl ? "다른 파일 선택" : "파일 선택"}
              <input
                id="imageFile"
                type="file"
                accept={ACCEPT_ATTR}
                onChange={handleFile}
                disabled={uploading}
                className="sr-only"
              />
            </label>
            <p className="text-xs text-zinc-500">PNG·JPG·WEBP·GIF, 5MB 이하</p>
          </div>
        </div>
        <input
          id="imageUrl"
          type="text"
          inputMode="url"
          aria-label="이미지 주소"
          placeholder="또는 이미지 주소 입력 (https://… 또는 /images/…)"
          value={values.imageUrl}
          onChange={(e) => set("imageUrl", e.target.value)}
          className={inputClass(errors.imageUrl)}
          aria-invalid={!!errors.imageUrl}
        />
      </Field>

      <label className="flex items-center gap-2 text-sm">
        <input
          type="checkbox"
          checked={values.onSale}
          onChange={(e) => set("onSale", e.target.checked)}
          className="h-4 w-4"
        />
        판매중
      </label>

      <div className="flex gap-2">
        <button
          type="submit"
          disabled={pending || uploading}
          className="rounded-md bg-zinc-900 px-5 py-2 text-sm text-white hover:bg-zinc-700 disabled:opacity-50 dark:bg-zinc-100 dark:text-zinc-900 dark:hover:bg-zinc-300"
        >
          {pending ? "저장 중…" : isEdit ? "수정" : "등록"}
        </button>
        <Link
          href="/admin/products"
          className="rounded-md border border-zinc-300 px-5 py-2 text-sm hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900"
        >
          취소
        </Link>
      </div>
    </form>
  );
}

function inputClass(error?: string) {
  return [
    "w-full rounded-md border bg-transparent px-3 py-2 text-sm outline-none focus:ring-2",
    error
      ? "border-red-400 focus:ring-red-200 dark:border-red-700 dark:focus:ring-red-900"
      : "border-zinc-300 focus:ring-zinc-200 dark:border-zinc-700 dark:focus:ring-zinc-800",
  ].join(" ");
}

function Field({
  label,
  htmlFor,
  required,
  error,
  count,
  children,
}: {
  label: string;
  htmlFor: string;
  required?: boolean;
  error?: string;
  count?: number;
  children: React.ReactNode;
}) {
  return (
    <div className="flex flex-col gap-1.5">
      <div className="flex items-baseline justify-between">
        <label htmlFor={htmlFor} className="text-sm font-medium">
          {label}
          {required && <span className="ml-0.5 text-red-500">*</span>}
        </label>
        {count !== undefined && (
          <span className={`text-xs ${count > MAX_TEXT ? "text-red-500" : "text-zinc-400"}`}>
            {count}/{MAX_TEXT}
          </span>
        )}
      </div>
      {children}
      {error && <p className="text-xs text-red-600 dark:text-red-400">{error}</p>}
    </div>
  );
}
