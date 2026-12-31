#!/bin/bash
# 只停止本项目本机开发服务；Docker 版请使用 docker compose down。
ROOT="$(cd "$(dirname "$0")/.." && pwd -P)"

stop_local() {
  local port="$1" expected="$ROOT/$2" pid cwd
  for pid in $(lsof -nP -iTCP:"$port" -sTCP:LISTEN -t 2>/dev/null); do
    cwd=$(lsof -a -p "$pid" -d cwd -Fn 2>/dev/null | sed -n 's/^n//p')
    if [ "$cwd" != "$expected" ]; then
      echo "跳过非本项目进程（端口 $port，PID $pid）。Docker 版请用 docker compose down。"
      continue
    fi
    echo "停止本机服务 $2（端口 $port，PID $pid）"
    kill "$pid"
  done
}

stop_local 8081 front/cate-client
stop_local 8090 front/cate-manage
stop_local 8888 cate-server
