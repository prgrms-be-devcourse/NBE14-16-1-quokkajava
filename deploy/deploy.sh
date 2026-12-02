#!/usr/bin/env bash
# 서버에서 실행: 브랜치의 최신 코드를 받아 이미지를 다시 빌드하고 띄운다.
#   ./deploy/deploy.sh            # 지금 브랜치
#   ./deploy/deploy.sh main       # main으로 바꿔서
set -euo pipefail
cd "$(dirname "$0")/.."

branch="${1:-$(git rev-parse --abbrev-ref HEAD)}"
git fetch origin "$branch"
git checkout "$branch"
git reset --hard "origin/$branch"

# 처음 한 번: DB 비밀번호를 무작위로 만들어 deploy/.env에 둔다(git에 올라가지 않는다).
if [ ! -f deploy/.env ]; then
  umask 077
  {
    echo "DOMAIN=cafe.haroobuzii.com"
    echo "DB_PASSWORD=$(openssl rand -hex 24)"
    echo "MYSQL_ROOT_PASSWORD=$(openssl rand -hex 24)"
  } > deploy/.env
  echo "deploy/.env를 새로 만들었습니다."
fi

docker network inspect edge > /dev/null 2>&1 || docker network create edge

docker compose -f deploy/compose.yml --env-file deploy/.env up -d --build
docker image prune -f > /dev/null
docker compose -f deploy/compose.yml --env-file deploy/.env ps
