# 배포 (OCI 서버)

발표·시연용으로 **https://cafe.haroobuzii.com** 에 띄운다. **2026-12-04(금)에 내린다.**

| 주소 | 내용 |
|---|---|
| https://cafe.haroobuzii.com | 고객 화면 |
| https://cafe.haroobuzii.com/admin | 관리자 화면 (비밀번호 없음, 누구나 접근 가능) |
| https://cafe.haroobuzii.com/swagger-ui/index.html | API 문서 |

> 관리자 화면이 공개돼 있어서, 접속한 사람은 누구나 모든 주문의 이메일·주소를 볼 수 있다. 시연할 때는 실제 개인정보 대신 `test@example.com` 같은 값을 쓴다.

## 구성

```
인터넷 ─▶ Caddy (HTTPS, chzzk 프로젝트 소유) ──edge 네트워크──┬─▶ front  (Next.js, next start :3000)
                                                              └─▶ back   (Spring Boot, mysql 프로필 :8080)
                                                                    │ internal 네트워크
                                                                    ▼
                                                                   db (MySQL 8.4)
```

- **Caddy가 경로로 나눈다**: `/api/*`, `/images/*`, `/uploads/*`, `/swagger-ui*`, `/v3/api-docs*` 는 back으로, 나머지는 front로 간다. 화면과 API가 같은 주소라서 CORS 설정은 바꾸지 않았다(`localhost:3000` 그대로).
- **입구(Caddy)는 이 저장소에 없다.** 같은 서버에서 이미 돌고 있던 다른 프로젝트(chzzk)의 Caddy가 80/443을 쓰고 있어서, 그 설정(chzzk 저장소 `deploy/compose.yml`)에 `cafe.haroobuzii.com` 블록을 추가했다. 그래서 도메인이나 경로 규칙을 바꾸려면 그쪽을 고쳐야 한다.
- `NEXT_PUBLIC_API_BASE_URL=https://cafe.haroobuzii.com` 을 front 이미지를 빌드할 때 넣는다.
- 데이터는 Docker 볼륨에 둔다: `cafe_db-data`(MySQL), `cafe_uploads`(관리자가 올린 상품 이미지). 컨테이너를 다시 띄워도 남는다.
- 처음 띄우면 `BaseInitData`가 상품 4개를 넣는다.
- 컨테이너마다 CPU·메모리 상한이 걸려 있어서, 카페에 트래픽이 몰려도 같은 서버의 다른 서비스는 영향을 받지 않는다.

## 업데이트 (새 코드 반영)

서버에 SSH로 접속해서:

```bash
cd /srv/cafe
./deploy/deploy.sh          # 지금 브랜치(deploy/oci)의 최신 코드로
./deploy/deploy.sh main     # 이 PR이 merge된 뒤에는 main으로
```

처음 실행하면 DB 비밀번호를 무작위로 만들어 `deploy/.env`(git 제외)에 저장한다.

## 자주 쓰는 명령

```bash
cd /srv/cafe
docker compose -f deploy/compose.yml --env-file deploy/.env ps          # 상태
docker compose -f deploy/compose.yml --env-file deploy/.env logs -f back # 백엔드 로그
```

**데이터 초기화** (누가 상품을 지우거나 이상한 데이터를 넣었을 때. 상품 4개 상태로 돌아간다):

```bash
docker compose -f deploy/compose.yml --env-file deploy/.env down --volumes
./deploy/deploy.sh
```

**긴급히 끄기**: `docker compose -f deploy/compose.yml --env-file deploy/.env stop`. 서버에 접속할 수 없으면 Cloudflare DNS에서 `cafe` 레코드를 지운다.

## 발표 후 정리 (2026-12-04)

1. 서버에서 `/srv/cafe/deploy/teardown.sh` 실행 → `sudo rm -rf /srv/cafe`
2. chzzk 저장소 `deploy/compose.yml` 에서 `cafe.haroobuzii.com` 블록, caddy의 `edge` 네트워크, 최상위 `networks.edge` 를 지우는 커밋을 하고 서버에 반영 → `docker network rm edge`
3. Cloudflare → `haroobuzii.com` → DNS 에서 `cafe` A 레코드 삭제
