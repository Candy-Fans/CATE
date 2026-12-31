# CATE 1.1.4 · 校园美食点评系统

CATE 是一个校园美食点评学习项目。用户可以按餐厅和窗口找菜品，浏览合集与推荐，收藏、评论和评分。运营人员和管理员使用同一账号登录，按权限进入管理中心。

[![CATE 用户端首页](docs/images/client-home.png)](docs/images/client-home-full.png)

## 快速开始

安装并启动 Docker 和 Docker Compose 后，在终端执行：

```bash
git clone https://github.com/Candy-Fans/CATE.git
cd CATE
docker compose up --build -d --wait
```

打开 <http://localhost:8081/>。管理人员登录后点击「管理中心」进入 `/admin/`，无需再次登录。两个前端通过 `/api/` 访问同一后端。停止服务并保留数据：`docker compose down`。

**首次启动自动建库，不需要手动导入 SQL。** 已有 1.1.3 环境无需迁移。若仍使用 1.1.2 数据卷，请先阅读 [Docker 升级步骤](docs/DOCKER.md#upgrade-113)。

### 演示账号

新库提供以下账号，演示密码均为 `123456`，仅限本地体验。

| 登录账号 | 身份 | 主要权限 |
| --- | --- | --- |
| `student` | 普通用户 | 浏览、收藏、评论、评分，无管理入口 |
| `guest` | 只读管理员 | 查看授权的业务列表，不可编辑 |
| `ops` | 运营 | 维护窗口、菜品和合集，管理收藏和评论 |
| `demo-admin` | 超级管理员 | 全部管理权限，包括用户、角色和菜单管理 |

## 账号与权限

- **注册**：填写登录账号、密码、确认密码和图片验证码。验证码为 5 位，不区分大小写，5 分钟有效，绑定浏览器会话并且只能使用一次。后台添加用户使用相同流程。
- **登录账号**：新账号 3–20 位，英文字母开头，可使用英文字母、数字、下划线和短横线。统一保存为小写，唯一且不可修改。历史账号仍可使用原登录名。
- **公开昵称**：系统自动生成，可在「头像 → 设置 → 基本资料」修改昵称、头像和密码。昵称允许重复，支持 2–20 个汉字、英文字母、数字、下划线或短横线，不允许纯符号或冒充官方。评论区仅获取昵称和头像。
- **权限**：Sa-Token 负责登录认证，数据库中的角色和菜单决定管理入口、页面、按钮与接口权限。新注册用户只有 `user` 角色。角色变更后接口按新权限校验，刷新页面更新入口；停用账号会注销会话。
- **身份交接**：在「系统管理 → 用户管理 → 修改身份」单选管理身份。基础用户角色始终保留，选择「普通用户」会撤销管理权限。不能自行降权、停用或删除自己。交接超管时，请先授权并验证另一账号，再由对方调整原账号身份。

## 数据库：初始化与升级二选一

| 场景 | 要执行的 SQL |
| --- | --- |
| Docker 新数据卷 | 自动导入 [sql/cate.sql](sql/cate.sql) |
| 手动安装到全新空库 | 只导入 [sql/cate.sql](sql/cate.sql) 一次，已包含昵称和演示数据 |
| 已有 1.1.2 库 | 备份并停止写入后，只执行 [V1.1.3__add_nickname.sql](sql/migrations/V1.1.3__add_nickname.sql) |
| 已有 1.1.3 或 1.1.4 库 | 不执行 SQL，不重建库或数据卷 |

为了兼容现有安装，库名沿用 `cate_demo_v112`，不代表必须先安装 1.1.2。更早的数据库结构不支持直接套用上述迁移。请勿将初始化脚本导入已有数据的库。

## 本机开发

使用 JDK 8、Maven 3、MySQL 8.0、Node.js 14 和 npm 6。后端为 Spring Boot 2.3.7、MyBatis、Druid 和 Sa-Token；两个前端均使用 Vue 2、Vue Router、Vuex、Element UI 和 Webpack 3。

- **macOS 辅助脚本**：安装依赖并配置根目录 `.env.local` 后，执行 `./scripts/start-local.sh`，停止应用执行 `./scripts/stop-local.sh`。脚本不负责停止 MySQL 或 Docker。
- **手动运行**：按 [本机开发与测试](docs/DEVELOPMENT.md) 建库、设置环境变量，分别启动后端和两个前端。管理端开发服务器端口 `8090` 仅供用户端代理。
- **Docker**：见 [部署、升级与排错](docs/DOCKER.md)。旧版 1.0.0 镜像说明保留在 [历史分支](https://github.com/Candy-Fans/CATE/tree/legacy/main-before-v1.1.3)，不适用于当前主线。

## 项目结构

```text
CATE/
├── cate-server/          # Spring Boot 后端和演示图片
├── front/
│   ├── cate-client/      # 用户端
│   ├── cate-manage/      # 管理端
│   └── account-rules.js  # 共享账号和昵称校验规则
├── sql/
│   ├── cate.sql          # 当前版本完整初始化脚本
│   └── migrations/       # 已有库的增量升级脚本
├── deploy/               # Dockerfile、Nginx 和构建配置
├── scripts/              # 本机启动和停止脚本
├── docs/                 # 开发、部署文档和截图
├── compose.yaml          # 从源码构建的同源部署
└── CHANGELOG.md          # 版本变更记录
```

## 数据与安全

请勿提交真实凭据、数据库备份和用户上传文件。`.env.example` 和 `.env.docker.example` 仅作模板；本机配置使用 `.env.local`，Docker 配置使用 `.env`。演示密码和示例密钥不可用于生产。图片验证码不能替代请求限流。

本仓库用于个人学习、实践和持续改进。项目部分内容基于网络教程和其他示例代码，仅供个人参考学习。详见 [版本变更记录](CHANGELOG.md)。
