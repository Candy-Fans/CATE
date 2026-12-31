# CATE 第一期安全加固 · 实现计划

日期：2026-12-07
范围：只改安全与鉴权，不改业务模型、不升级框架（Spring Boot 2.3.7 / Vue 2 保持不动）。

## 目标与验收

| # | 项 | 验收方式 |
|---|---|---|
| 1 | 密码改 BCrypt，兼容存量 AES 密文并惰性升级 | 新注册用户 DB 中为 `$2a$` 开头；老账号仍可登录且登录后密文被改写 |
| 2 | Sa-Token 真正生效：公开浏览白名单，其余必须登录，`/admin/**` 必须管理员 | 未登录调用 `/food/delete` 返回 401 |
| 3 | 归属校验：只能改自己的资料/收藏/评论/评分 | A 用户带 B 的 id 调 `/consumer/update` 返回 403 |
| 4 | 响应不再包含密码 | `/consumer/selectByPrimaryKey` 返回体无 password 字段 |
| 5 | CORS 收白名单 | 预检请求仅对 8081/8090 放行 |
| 6 | 上传白名单 + 大小限制 + UUID 重命名 | 上传 .jsp 被拒；文件名不含原始名 |
| 7 | Druid 监控台只允许本机 | 非 127.0.0.1 访问 `/druid/` 被拒 |
| 8 | 删除类接口 GET → POST | 7 个接口 GET 返回 405，POST 正常 |
| 9 | 双前端共用 cookie 冲突 → 改 header 传 token | 管理端与用户端可同时登录 |

## 关键决策（Ruling）

- **R1**：不引入 spring-boot-starter-security，只用 `spring-security-crypto` 的 BCrypt，避免自动配置把全部接口锁死。
- **R2**：存量 AES 密码不做离线批量迁移，登录成功时惰性改写为 BCrypt；`CATE_CIPHER_KEY` 仅用于兼容旧密文，第二期移除。
- **R3**：两个前端同域不同端口共享 cookie，原 cookie 方案会导致管理员登录顶掉用户登录，所以改为 header（`satoken`）传 token，关闭 cookie 读取。
- **R4**：`/food/**` 同时被静态资源与控制器占用，不整体排除，改用"控制器只读接口逐个列入白名单 + 写接口显式校验管理员"。
- **R5**：`/consumer/add` 既是前台注册也是管理端新增用户，保持公开（仍受图片验证码保护）。

## 改动清单

后端
- `pom.xml` 增加 spring-security-crypto
- 新增 `utils/PasswordService.java`、`utils/AuthUtil.java`、`utils/UploadUtil.java`、`exception/ForbiddenException.java`、`exception/GlobalExceptionHandler.java`、`config/SaTokenConfigure.java`
- 改 `config/WebMvcConfig.java`（CORS）、`application-*.yml`、`cate.sql`
- 八个 Controller 加鉴权与归属校验、上传加固、删除改 POST

前端
- 两个 `api/http.js` 挂 token 头、捕获登录返回的 token
- 两个登录页保存 token，两个 Header 退出时清理
- 管理端 `api/index.js` 七处 delete 改 post

## 验证

1. `mvn -DskipTests package` 通过
2. 新增 `PasswordServiceTest` 覆盖 BCrypt / 旧密文 / 空值
3. 启动后 curl 脚本逐条打：未登录 401、越权 403、登录 200、越权改资料 403、上传 .jsp 拒绝
4. 两个前端 `npm run dev` 能登录并正常浏览

## 不在本期范围

DTO 分层、参数校验、分页、统一响应体、Spring Boot 3 升级、数据库字符集、前端重写。
## 验收结果（2026-12-07 09:35 实测）

构建：`mvn -DskipTests package` 通过，两个前端 dev 编译成功（`Compiled successfully`）。

接口实测（curl）：

| 场景 | 结果 |
| --- | --- |
| 匿名 GET `/food/allFood` | HTTP 401，`{"code":401,"msg":"请先登录"}` |
| 匿名 GET `/food/detail?foodId=33` | 200（公开浏览正常） |
| 匿名 GET `/consumer/publicInfo?id=52` | 200，只返回 id/username/avator |
| 管理员登录（demo-admin/123456） | 200，响应头带 `satoken` 且 `Access-Control-Expose-Headers: satoken` |
| 错误密码登录 | `{"code":400,"msg":"用户名或密码错误"}` |
| 普通用户 GET `/consumer/allConsumer` | 403 需要管理员权限 |
| 普通用户 GET `/consumer/selectByPrimaryKey?id=52`（自己） | 200 |
| 普通用户 GET `/consumer/selectByPrimaryKey?id=1`（他人） | 403 只能操作自己的数据 |
| 普通用户 POST `/food/delete` | 403 需要管理员权限 |
| 管理员 GET `/food/delete?id=1` | HTTP 405 请求方式不支持 |
| 管理员 POST `/food/delete`（不存在 id） | 200 `false` |
| 上传 `.jsp` | 400 只允许图片类型 |
| 上传 png | 200，返回 `/img/foodPic/<uuid>.png`，URL 可访问 |
| 用户列表接口 | 响应体不含 `password` 字段 |

补充改动（本轮验证时发现并修掉）：

- `GlobalExceptionHandler` 增加 HTTP 状态码标注（401/403/400/405），并新增 `HttpRequestMethodNotSupportedException` 处理，避免 GET 调删除接口被兜底成 500。
- 登录失败返回 `code=400` 而非默认 500。
- 新增 `/consumer/publicInfo`（公开、仅昵称头像）并加入白名单——`selectByPrimaryKey` 收紧为仅本人后，评论区展示他人昵称头像必须走这个接口；前端 `Comment.vue` 已切换。

遗留待确认：

- `ConsumerController.addConsumer` 现在要求手机号非空（`phone_num` 有唯一索引）；管理端新增用户时不填手机号会失败。
- 测试过程把本地库 `consumer` 表 id=52（用户名 `123`）的密码改成了 BCrypt(`123456`)，原值未备份。
- `updateFoodUrl` 上传接口现仅允许图片，前端该入口已注释，属死接口。
