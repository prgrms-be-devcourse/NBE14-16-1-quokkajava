#!/usr/bin/env bash
# 서버에서 실행: 쿼카카페 컨테이너·DB·업로드 이미지를 모두 지운다. 되돌릴 수 없다.
# 그다음 할 일은 README.md "발표 후 정리"를 본다.
set -euo pipefail
cd "$(dirname "$0")/.."

read -r -p "쿼카카페 데이터(DB·이미지)를 모두 지웁니다. 계속할까요? (yes) " answer
[ "$answer" = "yes" ] || { echo "취소했습니다."; exit 1; }

docker compose -f deploy/compose.yml --env-file deploy/.env down --volumes --rmi local
echo "끝났습니다. 이 폴더(/srv/cafe)는 직접 지우세요: sudo rm -rf /srv/cafe"
