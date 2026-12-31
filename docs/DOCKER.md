# CATE · Docker 部署

使用项目根目录的 [compose.yaml](../compose.yaml) 从源码构建。只需要 Docker 和 Docker Compose，不需要在宿主机安装 Java、Node.js 或 MySQL。所有命令均在仓库根目录执行。

## 构建并启动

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

默认仅绑定 `127.0.0.1:8081`。数据库和上传文件保存在 Docker 数据卷中，重启服务不会重复导入演示数据。

在 Apple Silicon 上，用户端构建阶段使用 Linux/amd64 以兼容 `node-sass 4.14.1`，运行阶段仍使用原生架构。

## 常用操作

```bash
docker compose logs --tail 100 backend
docker compose stop
docker compose start
docker compose down
```

`docker compose down` 默认保留数据卷。**请勿随意添加 `--volumes`**，否则数据库和上传文件也会被删除。

可复制 [.env.docker.example](../.env.docker.example) 为根目录 `.env`，修改 `CATE_CLIENT_PORT` 等配置后重新执行 `docker compose up -d --wait`。不要用本机开发的 `.env.example` 替代它。已有 MySQL 数据卷不会因为修改 `.env` 而自动重设账号密码。

如果需要并行验证新安装，请显式使用不同的项目名、镜像前缀和宿主机端口，例如：

```bash
CATE_IMAGE_PREFIX=cate-check CATE_CLIENT_PORT=8090 docker compose -p cate-check up -d --build --wait
```

端口 `8090` 必须空闲。查看或停止这套环境时也需指定 `-p cate-check`，避免操作默认项目。
