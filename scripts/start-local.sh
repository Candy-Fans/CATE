#!/bin/bash
# CATE 本地开发环境一键启动（macOS）
set -e
# 依赖：JDK 8、Maven、Node.js 14、MySQL 8（本机安装路径见下方变量）

ROOT="$(cd "$(dirname "$0")/.." && pwd -P)"
export JAVA_HOME=/Library/Java/JavaVirtualMachines/jdk-1.8.jdk/Contents/Home
export PATH="$JAVA_HOME/bin:$HOME/tools/apache-maven-3.9.9/bin:$HOME/.nvm/versions/node/v14.21.3/bin:/opt/homebrew/opt/mysql@8.0/bin:/opt/homebrew/bin:/usr/bin:/bin:/usr/sbin:/sbin"

# 本机配置不进入版本库；仅解析指定变量，优先使用已有环境变量。
if [ -f "$ROOT/.env.local" ]; then
  while IFS='=' read -r key value || [ -n "$key" ]; do
    case "$key" in
      CATE_DB_USERNAME|CATE_DB_PASSWORD|CATE_DRUID_USERNAME|CATE_DRUID_PASSWORD|CATE_CIPHER_KEY)
        if [ -z "${!key}" ]; then export "$key=$value"; fi ;;
    esac
  done < "$ROOT/.env.local"
fi
export CATE_DB_USERNAME="${CATE_DB_USERNAME:-root}"
export CATE_DRUID_USERNAME="${CATE_DRUID_USERNAME:-admin}"
: "${CATE_DB_PASSWORD:?请在环境变量或 .env.local 中配置 CATE_DB_PASSWORD}"
: "${CATE_DRUID_PASSWORD:?请配置 CATE_DRUID_PASSWORD}"
: "${CATE_CIPHER_KEY:?请配置 CATE_CIPHER_KEY}"

# 仅供用户端的 /admin/ 代理使用
MANAGE_PORT=8090

LOG_DIR="$ROOT/logs"
mkdir -p "$LOG_DIR"

port_in_use() { lsof -nP -iTCP:"$1" -sTCP:LISTEN >/dev/null 2>&1; }

# 避免误用旧进程或旧库；仅在独立的本机演示库中首次初始化。
for port in 8888 8081 "$MANAGE_PORT"; do
  if port_in_use "$port"; then
    echo "端口 $port 已被占用，请先确认原服务并手动停止，未启动新版。" >&2
    exit 1
  fi
done
export CATE_DB_URL='jdbc:mysql://localhost:3306/cate_demo_v112?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=GMT%2B8'

# 1. MySQL
if port_in_use 3306; then
  echo "[1/3] MySQL 已在运行（3306）"
else
  echo "[1/3] 启动 MySQL ..."
  nohup /opt/homebrew/opt/mysql@8.0/bin/mysqld_safe --datadir=/opt/homebrew/var/mysql </dev/null >/dev/null 2>&1 &
  for i in $(seq 1 30); do port_in_use 3306 && break; sleep 1; done
  port_in_use 3306 || { echo "MySQL 启动失败，请手动检查" >&2; exit 1; }
fi

db() { MYSQL_PWD="$CATE_DB_PASSWORD" mysql --default-character-set=utf8mb4 --protocol=tcp -h 127.0.0.1 -P 3306 -u "$CATE_DB_USERNAME" "$@"; }
schema=$(db -Nse "SELECT SCHEMA_NAME FROM information_schema.SCHEMATA WHERE SCHEMA_NAME = 'cate_demo_v112'")
if [ -z "$schema" ]; then
  db -e 'CREATE DATABASE cate_demo_v112 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci'
  db cate_demo_v112 < "$ROOT/sql/cate.sql"
else
  # 已有库不重复导入。只对具有 1.1.2 统一账号结构且缺少非空昵称的库补迁移。
  db cate_demo_v112 -e 'SELECT avatar FROM consumer LIMIT 0; SELECT canteen_code FROM food_window LIMIT 0; SELECT user_id FROM user_role LIMIT 0;'
  nullable=$(db cate_demo_v112 -Nse "SELECT is_nullable FROM information_schema.columns WHERE table_schema=DATABASE() AND table_name='consumer' AND column_name='nickname'")
  if [ "$nullable" != NO ]; then
    db cate_demo_v112 < "$ROOT/sql/migrations/V1.1.3__add_nickname.sql"
  fi
fi
db cate_demo_v112 -e 'SELECT avatar, nickname FROM consumer LIMIT 0; SELECT canteen_code FROM food_window LIMIT 0; SELECT user_id FROM user_role LIMIT 0;'

echo "[2/3] 构建并启动后端 ..."
settings=()
if [ -f "$HOME/tools/maven-settings.xml" ]; then settings=(-s "$HOME/tools/maven-settings.xml"); fi
( cd "$ROOT/cate-server" && mvn "${settings[@]}" -B -DskipTests clean package )
nohup sh -c "cd '$ROOT/cate-server' && exec '$JAVA_HOME/bin/java' -jar target/cate-0.0.1-SNAPSHOT.jar" \
  </dev/null >"$LOG_DIR/server.log" 2>&1 &
for i in $(seq 1 40); do port_in_use 8888 && break; sleep 1; done
port_in_use 8888 || { echo '后端启动失败，请查看 logs/server.log'; exit 1; }

echo "[3/3] 启动同源前端 ..."
PORT="$MANAGE_PORT" nohup sh -c "cd '$ROOT/front/cate-manage' && exec npm run dev" \
  </dev/null >"$LOG_DIR/manage.log" 2>&1 &
PORT=8081 nohup sh -c "cd '$ROOT/front/cate-client' && exec npm run dev" \
  </dev/null >"$LOG_DIR/client.log" 2>&1 &
for i in $(seq 1 60); do
  if curl -fsS http://localhost:8081/admin/ 2>/dev/null | grep -q '/admin/app.js' && \
     curl -fsS http://localhost:8081/api/foodWindow/allFoodWindow >/dev/null 2>&1; then
    echo 'CATE: http://localhost:8081/  登录后从首页进入管理中心。'
    exit 0
  fi
  sleep 1
done
echo '启动检查超时，请查看 logs/ 下各服务日志。' >&2
exit 1
