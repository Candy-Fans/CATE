# CATE · Docker 部署

本文对应当前 `main`，使用项目根目录的 [compose.yaml](../compose.yaml) 从源码构建。只需要 Docker 和 Docker Compose，不需要在宿主机安装 Java、Node.js 或 MySQL。所有命令均在仓库根目录执行。

## 新装或从 1.1.3 更新

```bash
docker compose up --build -d --wait
docker compose ps
```

访问 <http://localhost:8081/>，使用 [演示账号](../README.md#演示账号) 登录。有权限的用户可从导航栏进入管理中心。

| 服务 | 职责 |
| --- | --- |
| `web` | Nginx 在同一端口提供用户端 `/` 和管理端 `/admin/`，并代理 `/api/` |
| `backend` | Java 8 / Spring Boot，内部端口 `8888` |
| `mysql` | MySQL 8.0，内部端口 `3306`；空卷首次启动只执行 [sql/cate.sql](../sql/cate.sql) |

默认仅绑定 `127.0.0.1:8081`。项目名 `cate-v11`、卷 `mysql-v112-data` 和库名 `cate_demo_v112` 保持不变。1.1.3 升级到 1.1.4 不需要手动执行 SQL。已有卷不会重新运行初始化脚本。后端重启后可能需要重新登录。

在 Apple Silicon 上，用户端构建阶段使用 Linux/amd64 以兼容 `node-sass 4.14.1`，运行阶段仍使用原生架构。

<a id="upgrade-113"></a>
## 从 1.1.2 数据卷升级

仅适用于已有 `consumer.avatar`、`user_role` 和 `food_window.canteen_code`，尚未增加 `consumer.nickname` 的 1.1.2 库。确认使用原 Compose 项目、数据卷和凭据，先备份数据库。不要重新导入完整初始化文件。

以下示例使用 Bash 或 zsh。每一步成功后再继续：

```bash
docker compose build
docker compose stop web backend
docker compose up -d --no-build mysql
```

等待 MySQL 可以连接。缺少 `nickname` 时新版健康检查暂时无法通过，先使用以下查询确认原库结构和连接：

```bash
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql -u "$MYSQL_USER" "$MYSQL_DATABASE" -e "SELECT avatar FROM consumer LIMIT 0; SELECT user_id FROM user_role LIMIT 0; SELECT canteen_code FROM food_window LIMIT 0; SHOW COLUMNS FROM consumer"'
```

如连接失败，先检查 `docker compose logs mysql`。确认是目标库后，仅执行昵称迁移并启动其余服务：

```bash
docker compose exec -T mysql sh -c 'MYSQL_PWD="$MYSQL_PASSWORD" mysql --default-character-set=utf8mb4 -u "$MYSQL_USER" "$MYSQL_DATABASE"' < sql/migrations/V1.1.3__add_nickname.sql
docker compose up -d --no-build --wait
```

[昵称迁移](../sql/migrations/V1.1.3__add_nickname.sql) 只填充缺失的昵称，可重复执行，不会重置用户已设置的昵称。更早的 `cate` 或 `cate_demo_v11` 库不适用。

## 常用操作

```bash
docker compose logs --tail 100 backend
docker compose stop
docker compose start
docker compose down
```

`down` 默认保留数据库和上传文件卷。**不要使用 `down --volumes` 处理升级或连接错误**，它会删除项目数据卷。

可复制 [.env.docker.example](../.env.docker.example) 为根目录 `.env`，修改 `CATE_CLIENT_PORT` 等配置后重新执行 `docker compose up -d --wait`。不要用本机开发的 `.env.example` 替代它。已有 MySQL 数据卷不会因为修改 `.env` 而自动重设账号密码。

如果需要并行验证新安装，请显式使用不同的项目名、镜像前缀和宿主机端口，例如：

```bash
CATE_IMAGE_PREFIX=cate-check CATE_CLIENT_PORT=8090 docker compose -p cate-check up -d --build --wait
```

端口 `8090` 必须空闲。查看或停止这套环境时也需指定 `-p cate-check`，避免操作默认项目。

## 旧版 1.0.0 已发布镜像

旧版是用户端和管理端分端口部署，不含当前账号和权限改造。其 [发布配置](https://github.com/Candy-Fans/CATE/blob/legacy/main-before-v1.1.3/compose.release.yaml) 和 [离线分享说明](https://github.com/Candy-Fans/CATE/blob/legacy/main-before-v1.1.3/docs/DOCKER.md) 在保留分支，主线不再维护副本。需要体验旧版时请在独立目录操作：

```bash
git clone --single-branch --branch legacy/main-before-v1.1.3 https://github.com/Candy-Fans/CATE.git CATE-legacy
cd CATE-legacy
docker compose -f compose.release.yaml up --pull always -d --wait
```

旧版默认用户端 `8081`、管理端 `8080`，与当前主线并行时要为其中一套修改用户端端口。请勿混用两版的镜像和数据库卷。
