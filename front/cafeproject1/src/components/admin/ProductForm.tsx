"use client";

import Link from "next/link";
import { useRouter } from "next/navigation";
import { useEffect, useState, useTransition } from "react";
import { ApiError } from "@/lib/api/client";
import { createProduct, modifyProduct } from "@/lib/api/product";
import { ACCEPT_ATTR, checkImageFile, deleteUploadedImage, uploadProductImage } from "@/lib/api/upload";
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
  PRICE_REQUIRED: "가격은 필수입니다.",
  PRICE_POSITIVE_OR_ZERO: "가격은 0 이상이어야 합니다.",
  PRICE_INTEGER: "가격은 정수로 입력해야 합니다.",
  PRICE_TOO_LARGE: "가격이 너무 큽니다.",
  // 백엔드 수정 API는 빈 값을 URL 형식 오류로 거절해서, 한 번 넣은 이미지를 지울 수 없다
  IMAGE_URL_CANNOT_CLEAR: "이미지 URL은 비울 수 없습니다. 다른 URL로만 바꿀 수 있습니다.",
};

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

function validate(v: Values, initial: Values, isEdit: boolean, hasFile: boolean): FieldErrors {
  const errors: FieldErrors = {};

  if (v.name.trim() === "") errors.name = MESSAGES.NAME_REQUIRED;
  if (v.origin.length > MAX_TEXT) errors.origin = MESSAGES.ORIGIN_SIZE;
  if (v.description.length > MAX_TEXT) errors.description = MESSAGES.DESCRIPTION_SIZE;

  // 이미지 주소가 허용되는지는 백엔드가 판단한다 (허용 목록은 백엔드 한 곳에만 있다)
  // 거절되면 서버 에러(400)의 사유가 이 입력칸 아래에 표시된다
  // 새 파일을 골랐으면 그 파일이 이미지가 되므로 주소 칸이 비어 있어도 된다
  if (!hasFile && v.imageUrl.trim() === "" && isEdit && initial.imageUrl !== "") {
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

  // 고른 파일은 [등록]/[수정]을 누를 때 올린다. 그 전까지는 브라우저 안에서만 미리보기
  // → 고르다 취소하거나 여러 번 바꿔도 서버에 파일이 남지 않는다
  const [pendingFile, setPendingFile] = useState<File | null>(null);
  const [localPreview, setLocalPreview] = useState<string | null>(null);

  // 미리보기 주소(blob:)는 바뀌거나 화면을 떠날 때 해제한다
  useEffect(() => {
    return () => {
      if (localPreview) URL.revokeObjectURL(localPreview);
    };
  }, [localPreview]);

  // 저장된 주소 미리보기: 그릴 수 있는 주소인지는 ProductImage가 판단한다 (못 그리면 "미리보기 없음")
  const previewSrc = values.imageUrl.trim() || null;

  function set<K extends keyof Values>(key: K, value: Values[K]) {
    setValues((prev) => ({ ...prev, [key]: value }));
    if (key in errors) setErrors((prev) => ({ ...prev, [key]: undefined }));
  }

  function handleFile(e: React.ChangeEvent<HTMLInputElement>) {
    const input = e.currentTarget;
    const file = input.files?.[0];
    input.value = ""; // 같은 파일을 다시 골라도 onChange가 불리도록
    if (!file) return;

    const problem = checkImageFile(file);
    if (problem) {
      setErrors((prev) => ({ ...prev, imageUrl: problem }));
      return;
    }
    setErrors((prev) => ({ ...prev, imageUrl: undefined }));
    setPendingFile(file);
    setLocalPreview(URL.createObjectURL(file));
  }

  function clearFile() {
    setPendingFile(null);
    setLocalPreview(null);
  }

  function handleSubmit(e: React.FormEvent<HTMLFormElement>) {
    e.preventDefault();
    setFormError(null);

    const clientErrors = validate(values, initial, isEdit, pendingFile !== null);
    setErrors(clientErrors);
    if (Object.keys(clientErrors).length > 0) return;

    startTransition(async () => {
      // 이번 저장에서 새로 올린 파일. 상품 저장이 실패하면 지운다
      let uploadedUrl: string | null = null;
      try {
        let current = values;
        if (pendingFile) {
          try {
            uploadedUrl = await uploadProductImage(pendingFile);
          } catch (err) {
            setErrors({ imageUrl: err instanceof Error ? err.message : "이미지를 올리지 못했습니다." });
            return;
          }
          current = { ...values, imageUrl: uploadedUrl };
        }

        if (isEdit) {
          const body = toModifyRequest(initial, current);
          if (Object.keys(body).length === 0) {
            setFormError("바뀐 내용이 없습니다.");
            return;
          }
          await modifyProduct(product.id, body);
          router.push(`/admin/products?updated=${product.id}`);
        } else {
          const rs = await createProduct(toCreateRequest(current));
          router.push(`/admin/products?created=${rs.data?.id ?? ""}`);
        }
        router.refresh();
      } catch (err) {
        if (uploadedUrl) void deleteUploadedImage(uploadedUrl);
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
          <div className="relative flex h-24 w-24 shrink-0 items-center justify-center overflow-hidden rounded-md border border-zinc-200 bg-zinc-100 dark:border-zinc-800 dark:bg-zinc-900">
            {localPreview ? (
              // 아직 올리지 않은 파일의 미리보기 (blob: 주소라 next/image를 쓰지 않는다)
              // eslint-disable-next-line @next/next/no-img-element
              <img src={localPreview} alt="상품 이미지 미리보기" className="h-full w-full object-cover" />
            ) : (
              <ProductImage
                src={previewSrc}
                alt="상품 이미지 미리보기"
                sizes="96px"
                fallbackText="미리보기 없음"
                fallbackClassName="text-xs text-center"
              />
            )}
          </div>
          <div className="flex min-w-0 flex-col gap-1.5">
            <label
              htmlFor="imageFile"
              aria-disabled={pending}
              className={`w-fit cursor-pointer rounded-md border border-zinc-300 px-4 py-2 text-sm hover:bg-zinc-100 focus-within:ring-2 focus-within:ring-zinc-300 dark:border-zinc-700 dark:hover:bg-zinc-900 ${pending ? "pointer-events-none opacity-50" : ""}`}
            >
              {pendingFile || values.imageUrl ? "다른 파일 선택" : "파일 선택"}
              <input
                id="imageFile"
                type="file"
                accept={ACCEPT_ATTR}
                onChange={handleFile}
                disabled={pending}
                className="sr-only"
              />
            </label>
            <p className="text-xs text-zinc-500">PNG·JPG·WEBP·GIF, 5MB 이하 · 저장할 때 올라갑니다</p>
          </div>
        </div>
        {pendingFile ? (
          <div className="flex items-center justify-between gap-2 rounded-md border border-zinc-300 px-3 py-2 text-sm dark:border-zinc-700">
            <span className="truncate">선택한 파일: {pendingFile.name}</span>
            <button
              type="button"
              onClick={clearFile}
              disabled={pending}
              className="shrink-0 text-xs text-zinc-500 underline hover:text-zinc-900 dark:hover:text-zinc-100"
            >
              선택 취소
            </button>
          </div>
        ) : (
          <input
            id="imageUrl"
            type="text"
            inputMode="url"
            aria-label="이미지 주소"
            placeholder="또는 이미지 경로 입력 (/images/…)"
            value={values.imageUrl}
            onChange={(e) => set("imageUrl", e.target.value)}
            className={inputClass(errors.imageUrl)}
            aria-invalid={!!errors.imageUrl}
          />
        )}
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
          disabled={pending}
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
