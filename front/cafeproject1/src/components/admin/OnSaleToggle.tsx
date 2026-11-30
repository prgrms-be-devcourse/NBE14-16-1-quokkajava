"use client";

import { useRouter } from "next/navigation";
import { useState, useTransition } from "react";
import { ApiError } from "@/lib/api/client";
import { changeOnSale } from "@/lib/api/product";

type Props = {
  id: number;
  name: string;
  onSale: boolean;
};

const BTN = "whitespace-nowrap rounded-md border px-3 py-1 text-xs disabled:opacity-50";
const NEUTRAL = `${BTN} border-zinc-300 hover:bg-zinc-100 dark:border-zinc-700 dark:hover:bg-zinc-900`;
const DANGER = `${BTN} border-red-300 text-red-600 hover:bg-red-50 dark:border-red-800 dark:text-red-400 dark:hover:bg-red-950`;

// 판매중 ↔ 판매중지 전환. 삭제도 이 버튼(판매중지)으로 대신한다 (팀 결정)
// 브라우저 기본 confirm/alert 창은 환경에 따라 안 뜰 수 있어서, 확인과 에러를 화면 안에서 보여준다
export default function OnSaleToggle({ id, name, onSale }: Props) {
  const router = useRouter();
  const [pending, startTransition] = useTransition();
  const [confirming, setConfirming] = useState(false);
  const [error, setError] = useState<string | null>(null);

  function submit() {
    setError(null);
    startTransition(async () => {
      try {
        await changeOnSale(id, !onSale);
        setConfirming(false);
        router.refresh();
      } catch (e) {
        setError(e instanceof ApiError ? e.message : "판매 상태를 바꾸지 못했습니다.");
      }
    });
  }

  if (confirming) {
    return (
      <div className="flex flex-col items-end gap-1">
        <span className="whitespace-nowrap text-xs text-zinc-500">판매중지할까요?</span>
        <div className="flex gap-1">
          <button
            type="button"
            onClick={submit}
            disabled={pending}
            aria-label={`${name} 판매중지 확인`}
            className={DANGER}
          >
            {pending ? "처리 중…" : "확인"}
          </button>
          <button type="button" onClick={() => setConfirming(false)} disabled={pending} className={NEUTRAL}>
            취소
          </button>
        </div>
        {error && <span role="alert" className="text-xs text-red-600 dark:text-red-400">{error}</span>}
      </div>
    );
  }

  return (
    <div className="flex flex-col items-end gap-1">
      <button
        type="button"
        // 판매중지는 한 번 더 확인받고, 판매재개는 바로 처리한다
        onClick={onSale ? () => setConfirming(true) : submit}
        disabled={pending}
        className={onSale ? DANGER : NEUTRAL}
      >
        {pending ? "처리 중…" : onSale ? "판매중지" : "판매재개"}
      </button>
      {error && <span role="alert" className="text-xs text-red-600 dark:text-red-400">{error}</span>}
    </div>
  );
}
