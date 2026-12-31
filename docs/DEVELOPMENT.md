# 本机开发与测试

以下操作从仓库根目录执行。如只想体验系统，使用 [Docker 部署](DOCKER.md) 即可，不需要在本机重复安装依赖。

## 准备环境

使用 JDK 8、Maven 3、MySQL 8.0、Node.js 14 和 npm 6。先通过 `java -version`、`mvn -v`、`mysql --version`、`node -v`、`npm -v` 确认版本。两个前端要分别安装依赖：

```bash
cd front/cate-manage
npm install
cd ../cate-client
npm install
cd ../..
```

用户端依赖旧版 `node-sass`。如果本机平台没有适配的预编译包或旧 npm 镜像不可用，可直接使用 Docker 构建。Docker 在构建副本中处理旧镜像地址，不改仓库中的锁文件。

## 方式一：macOS 辅助脚本

检查 [启动脚本](../scripts/start-local.sh) 开头的 JDK、Maven、Node 和 Homebrew MySQL 路径是否匹配本机。首次运行将 [.env.example](../.env.example) 复制为根目录 `.env.local`，填写凭据；已有文件不要覆盖。每行按 `变量名=值` 填写，不加引号，终端环境变量优先。脚本固定连接 `localhost:3306/cate_demo_v112`，不读取 `CATE_DB_URL`。

```bash
./scripts/start-local.sh
# 使用完毕后停止本项目的后端和两个前端
./scripts/stop-local.sh
```

数据库不存在时，脚本会创建数据库并导入 [sql/cate.sql](../sql/cate.sql)，需要相应的建库权限。数据库已存在时，脚本只检查必要的表和字段，不重复导入。运行日志写入根目录 `logs/`，停止脚本不会关闭 MySQL 或 Docker。

## 方式二：手动启动

### 1. 初始化数据库

首次运行时，启动 MySQL，在仓库根目录执行 `mysql --default-character-set=utf8mb4 -u root -p`。登录后依次执行以下命令。仅向新建的空库导入一次；如果建库失败，请先检查原因，不要继续导入。

```sql
CREATE DATABASE cate_demo_v112 DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;
USE cate_demo_v112;
SOURCE sql/cate.sql;
EXIT;
```

### 2. 设置后端环境变量

Spring Boot 不会自动读取 `.env.local` 或 `.env.example`。在启动后端的同一个终端设置以下变量，或在 IDEA 的运行配置中填写。默认地址是 `localhost:3306/cate_demo_v112`，如有不同再设置 `CATE_DB_URL`，格式见 [.env.example](../.env.example)。演示密钥仅供本机开发，账号密码使用 BCrypt 哈希。

#### Windows PowerShell

```powershell
$env:CATE_DB_USERNAME = 'root'
$env:CATE_DB_PASSWORD = '替换为你的 MySQL 密码'
$env:CATE_DRUID_USERNAME = 'admin'
$env:CATE_DRUID_PASSWORD = '设置一个 Druid 监控页密码'
$env:CATE_CIPHER_KEY = '0123456789abcdef0123456789abcdef'
```

#### Windows CMD

```cmd
set CATE_DB_USERNAME=root
set CATE_DB_PASSWORD=替换为你的 MySQL 密码
set CATE_DRUID_USERNAME=admin
set CATE_DRUID_PASSWORD=设置一个 Druid 监控页密码
set CATE_CIPHER_KEY=0123456789abcdef0123456789abcdef
```

#### macOS / Linux

```bash
export CATE_DB_USERNAME=root
export CATE_DB_PASSWORD='替换为你的 MySQL 密码'
export CATE_DRUID_USERNAME=admin
export CATE_DRUID_PASSWORD='设置一个 Druid 监控页密码'
export CATE_CIPHER_KEY='0123456789abcdef0123456789abcdef'
```

### 3. 启动后端和两个前端

分别在三个终端从项目根目录执行：

```bash
# 终端一：后端
cd cate-server
mvn spring-boot:run
```

```bash
# 终端二：管理端内部开发服务
cd front/cate-manage
npm run dev
```

```bash
# 终端三：用户端与同源代理
cd front/cate-client
npm run dev
```

也可在 IDEA 中打开 `cate-server/pom.xml`，使用 JDK 8，在 `CateApplication` 的运行配置中设置环境变量，工作目录使用 `cate-server/`。手动启动的服务可以在各终端用 `Ctrl+C` 停止。

| 服务 | 本机地址 |
| --- | --- |
| 用户端及统一登录 | <http://localhost:8081/> |
| 管理中心 | <http://localhost:8081/admin/> |
| 管理端内部开发服务 | `127.0.0.1:8090`，通过用户端代理访问 |
| 后端与 Druid 监控 | <http://localhost:8888/>、<http://localhost:8888/druid/> |

端口被占用时先检查是否已有 Docker 或开发进程在运行。登录与页面跳转请始终使用同一个域名和端口，避免浏览器将两个前端视为不同来源。

## 构建与回归测试

在 `cate-server/` 下配置上述环境变量后运行 `mvn clean package`。只验证图片验证码、不连接数据库时，可执行 `mvn -Dtest=RegistrationCaptchaServiceTest,RegistrationCaptchaControllerTest test`。

完整集成测试会写入账号、角色和互动记录。务必准备**独立的 MySQL 实例**，使用 `sql/cate.sql` 初始化空库，并将 `CATE_DB_URL` 指向测试实例。不能仅凭库名判断是否隔离。确认后在 `cate-server/` 执行：

```bash
CATE_V11_INTEGRATION=true mvn test
```

分别在 `front/cate-client/`、`front/cate-manage/` 执行：

```bash
npm run unit -- --runInBand --coverage=false
npm run build
```
