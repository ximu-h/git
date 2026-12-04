# 学业任务台 · 学习任务管理系统 1.1（JavaWeb 版）

> 课程设计项目：把原 Spring Boot 版本改造为 **JSP + EL + JSTL + Servlet + Service + JDBC** 的经典 JavaWeb 三层应用，覆盖用户、角色、任务、审核、课程、专注、公告、日志等真实业务，并实现完整的任务状态流转与 RBAC 权限控制。

- 版本：1.3.2（JavaWeb 重构版 · 教师发布与任务维护）
- 构建产物：`study-task.war`
- 已验证环境：JDK 21.0.12、Maven 3.10.0、MySQL 8.0.42、Apache Tomcat 10.1.59、IntelliJ IDEA 2026.2.3
- 部署上下文：`/study-task`

---

## 1. 技术栈

| 层次 | 技术 |
| --- | --- |
| 视图层 | JSP、EL、JSTL 3.0（`jakarta.tags.*`）、HTML5、CSS3、原生 JavaScript、ECharts |
| 控制层 | Jakarta Servlet 6.0（纯 Servlet，未使用 Spring MVC / Spring Boot） |
| 业务层 | Service，手写事务模板 `Tx`，业务异常 `BusinessException` |
| 数据访问层 | JDBC + Apache Commons DBUtils 1.8.1 + DBCP2 2.11.0，全部手写 SQL / PreparedStatement |
| 数据库 | MySQL 8.x，13 张表，utf8mb4 |
| 安全 | BCrypt 密码散列、Session 登录态、CSRF Token、RBAC 权限过滤、操作日志 |
| 服务器 | Apache Tomcat 10.1（Jakarta EE 9+，满足“Tomcat 8.5 及以上”） |
| 构建 | Maven，`maven.compiler.release=17`，WAR 打包 |
| 版本管理 | Git |

> 说明：Tomcat 10 起 Servlet API 包名由 `javax.servlet` 迁移为 `jakarta.servlet`。本项目按本机 Tomcat 10.1 验证。若课程环境强制使用 Tomcat 8.5/9，需要把源码中的 `jakarta.*` 统一替换为 `javax.*`，并把 JSTL 依赖换为 1.2 版本；业务代码与页面结构无需改动。

---

## 2. 功能与角色

### 2.1 角色

| 角色 | 说明 | 主要权限 |
| --- | --- | --- |
| `ADMIN` 系统管理员 | 系统运行与数据维护 | 全部 15 项权限：看板、用户、角色、公告、课程模板、日志、审核、任务、教师发布、教师公告、课程管理、课程查看、专注、统计、个人中心 |
| `TEACHER` 教师 | 发布任务/公告、维护学生课表、审核任务 | 任务审核、课程管理、课程查看、教师发布任务、教师发布公告、统计、个人中心 |
| `STUDENT` 学生 | 执行个人任务、只读课程表 | 个人任务、课程表查看、番茄专注、统计、个人中心 |

### 2.2 权限清单（`sys_permission`）

| 编码 | 名称 | 模块 |
| --- | --- | --- |
| `task:manage` | 学习任务管理 | 任务 |
| `task:review` | 任务审核 | 审核 |
| `course:manage` | 课程表管理（教师维护学生课表） | 课程 |
| `course:view` | 课程表查看（学生只读） | 课程 |
| `pomodoro:use` | 专注计时 | 专注 |
| `stats:view` | 统计分析 | 统计 |
| `profile:manage` | 个人中心 | 个人 |
| `admin:user` | 用户管理 | 管理 |
| `admin:role` | 角色权限管理 | 管理 |
| `admin:notice` | 公告管理 | 管理 |
| `admin:course` | 课程模板管理 | 管理 |
| `admin:log` | 操作日志查看 | 管理 |
| `admin:dashboard` | 管理看板 | 管理 |
| `task:publish` | 教师发布/删除任务 | 任务 |
| `notice:publish` | 教师发布/删除公告 | 公告 |

权限在 `sys_role_permission` 中维护，管理员可在“角色权限”页面按模块勾选并保存，保存后对应角色用户重新登录或刷新权限即可生效。

### 2.3 核心业务

- **登录 / 注册 / 退出**：BCrypt 校验、停用账号拦截、登录后按角色跳转、登录重定向回原页面。
- **任务全流程**：创建 → 开始 → 提交审核 → 教师通过/驳回 → 学生重新开始或撤回 → 取消/删除；每次审核写入 `task_review` 审核留痕。`study_task.origin` 区分学生自建（`STUDENT`）与教师发布（`TEACHER`），教师发布任务学生只能执行、提交，不能编辑或删除。
- **教师任务发布**：教师选择学生后发布任务（`publisher_id` 记录发布人），可查看、筛选、修改和删除自己发布的任务；可修改状态为 `TODO/DOING/PENDING/REJECTED`，已通过或已取消的任务只读，接收学生与任务状态保持不变。学生端不显示编辑/删除入口，后端 Service 与条件 UPDATE 双重拒绝。
- **任务看板**：按 TODO / DOING / PENDING / REJECTED / APPROVED 五列展示，统计逾期与近期截止，教师发布任务带来源标识。
- **任务列表**：关键字、状态、课程、优先级组合筛选 + 分页。
- **教师审核**：待审核队列、审核工作台、审核记录、通过/驳回意见、学生历史。
- **课程表**：教师选择学生后增删改查其课程表（周视图、节次/周次、颜色、时间冲突校验）；学生端课程表只读，服务端拒绝学生的增删改请求。
- **番茄专注**：自定义 1–99 分钟（默认 25 分钟）、服务端到期自动结算、完成时记入学习统计并回写任务实际用时、历史记录。
- **统计报表**：学生个人统计、教师审核统计、管理员全局统计，ECharts 饼图/折线/柱状图。
- **公告**：管理员发布/编辑/删除/置顶；教师可发布、编辑、删除自己发布的公告；前台公告栏展示已发布公告。
- **后台管理**：用户增改/停用/重置密码、角色权限矩阵、公告、课程模板、操作日志查询与清理。
- **审计**：所有非 GET 写操作由 `OperationLogFilter` 记录操作人、模块、动作、URI、参数（密码脱敏）、IP、状态码、耗时、成功/失败。

---

## 3. 任务状态机

```mermaid
stateDiagram-v2
    [*] --> TODO: 创建任务
    TODO --> DOING: 开始
    TODO --> PENDING: 提交审核
    DOING --> PENDING: 提交审核
    REJECTED --> PENDING: 重新提交
    REJECTED --> DOING: 重新开始
    PENDING --> DOING: 撤回
    PENDING --> APPROVED: 教师通过
    PENDING --> REJECTED: 教师驳回
    TODO --> CANCELED: 取消
    DOING --> CANCELED: 取消
    REJECTED --> CANCELED: 取消
    APPROVED --> [*]
    CANCELED --> [*]
```

约束：

- 提交审核要求任务描述非空或预计时长大于 0。
- 只有 `PENDING` 状态可以审核；审核使用 `SELECT ... FOR UPDATE` + 条件更新，避免两位教师重复处理同一条任务。
- 驳回必须填写不少于 2 个字的意见。
- 只有 `TODO / DOING / REJECTED` 可以编辑；只有 `TODO / REJECTED / CANCELED` 可以软删除。
- 学生只能编辑/删除 `origin='STUDENT'` 的自建任务；教师发布任务（`origin='TEACHER'`）对学生只读，前端隐藏入口，后端 `updateBasic/softDelete` 的 SQL 条件再次限制。
- 教师只能修改/删除 `publisher_id` 等于自己的教师任务；修改仅限 `TODO/DOING/PENDING/REJECTED`，SQL 条件再次校验发布人与状态。学生课程表只读，课程增删改统一由教师端完成。
- `APPROVED`、`CANCELED` 为终态。

---

## 4. 目录结构

```text
javaweb-学习任务管理系统1.1/
├─ README.md
├─ docs/
│  ├─ 课程设计报告-JavaWeb版.md
│  ├─ AI辅助说明.md
│  └─ Git协作说明.md
└─ study-task/
   ├─ pom.xml
   ├─ sql/schema.sql                    # 建库建表 + 角色/权限种子数据
   └─ src/main/
      ├─ java/com/study/
      │  ├─ common/                     # 分页、事务、Web 工具、密码、JSON、日期
      │  ├─ entity/                     # User/Role/Permission/StudyTask/Course/...
      │  ├─ dao/                        # DBUtils + 手写 SQL
      │  ├─ service/                    # 认证、任务、审核、课程、专注、统计、公告、日志
      │  └─ web/
      │     ├─ AppContext.java          # 连接池 + DAO + Service 聚合
      │     ├─ filter/                  # Encoding/Csrf/Auth/Permission/NoCache/OperationLog
      │     ├─ listener/                # AppContextListener/SessionListener/DataInitializer
      │     └─ servlet/                 # 20 个 Servlet 控制器 + BaseServlet（含 3 个教师端控制器）
      ├─ resources/db.properties        # 数据库与连接池配置
      └─ webapp/
         ├─ WEB-INF/web.xml
         ├─ WEB-INF/views/              # 33 个 JSP 页面 + 6 个公共片段（含 teacher/ 教师端 6 页）
         ├─ WEB-INF/tags/               # task-card、pager 标签
         └─ assets/{css,js}             # app.css、app.js、echarts.min.js
```

---

## 5. 快速开始

### 5.1 环境要求

- JDK 17 及以上（已在 JDK 21 验证）
- Maven 3.8+
- MySQL 8.x
- Tomcat 10.1（Jakarta EE 9+）
- IntelliJ IDEA 2022+（已在 2026.2.3 验证）

### 5.2 初始化数据库

```bash
mysql -uroot -p < study-task/sql/schema.sql
```

脚本会重建 `study_task` 库及 13 张表，并写入 3 个角色、15 项权限、27 条角色权限映射。

> 从 1.2.0 升级到 1.3.0 时，可执行 `study-task/sql/upgrade_v1.3_teacher_permissions.sql`，它只新增 `publisher_id`、`origin` 字段和教师发布/公告/课程查看权限，不清空已有数据。全新安装直接执行 `schema.sql` 即可。

> 首次启动应用时，`DataInitializer` 会自动写入 5 个演示账号、课程、标签、9 条任务、审核记录、专注记录、公告和课程模板（仅当 `sys_user` 为空时执行）。

### 5.3 配置数据库

默认配置在 `study-task/src/main/resources/db.properties`：

```properties
jdbc.url=jdbc:mysql://127.0.0.1:3306/study_task?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=123456
```

也支持环境变量或 JVM 参数覆盖：

- 环境变量：`STUDY_DB_URL`、`STUDY_DB_USER`、`STUDY_DB_PASSWORD`
- JVM 参数：`-Dstudy.db.url=... -Dstudy.db.username=... -Dstudy.db.password=...`

### 5.4 构建

```bash
cd study-task
mvn clean package
```

产物：`study-task/target/study-task.war`。

### 5.5 部署到 Tomcat

1. 将 `study-task.war` 复制到 `%CATALINA_HOME%\webapps\`。
2. 启动 Tomcat。
3. 访问 <http://localhost:8080/study-task/login>。

---

## 6. 在 IntelliJ IDEA 2026.2.3 中启动

1. **打开项目**：`File → Open`，选择 `study-task/pom.xml`，以 Maven 项目导入。
2. **设置 SDK**：`File → Project Structure → Project`，SDK 选择 JDK 17 或 21，Language level 17。
3. **配置 Tomcat**：`Run → Edit Configurations → + → Tomcat Server → Local`。
   - Application server：选择本机 Tomcat 10.1 安装目录；
   - HTTP port：8080（被占用可改）；
   - 在 `Deployment` 页签点 `+ → Artifact`，选择 `study-task:war exploded`；
   - Application context：`/study-task`。
4. **先执行数据库脚本**，确认 `db.properties` 中的账号密码正确。
5. 点击运行，浏览器访问 <http://localhost:8080/study-task/login>。

> IDEA 首次运行会编译 JSP，控制台出现 TLD 扫描提示属正常现象。若 404，请检查 Deployment 的 Application context 是否为 `/study-task`。

---

## 7. 演示账号

| 账号 | 密码 | 角色 | 说明 |
| --- | --- | --- | --- |
| `admin` | `admin123` | 系统管理员 | 后台全部功能 |
| `teacher01` | `123456` | 教师 | 王建国，任务审核 |
| `teacher02` | `123456` | 教师 | 赵敏，任务审核 |
| `student01` | `123456` | 学生 | 李明，学号 20230101 |
| `student02` | `123456` | 学生 | 王小雨，学号 20230102 |

---

## 8. 安全设计

- **密码**：BCrypt（cost 10）散列存储，登录使用 `BCrypt.checkpw`，不保存明文。
- **会话**：登录成功后更换 Session ID，防止会话固定；退出使用 POST + CSRF。
- **CSRF**：`CsrfFilter` 为每个 Session 生成 Token，所有非 GET 请求校验 `_csrf` 参数或 `X-CSRF-Token` 请求头。
- **鉴权**：`AuthFilter` 拦截未登录请求，Ajax 返回 401 JSON，页面请求跳转登录并携带 `redirect`。
- **授权**：`PermissionFilter` 按 URL 前缀映射权限编码，权限不足返回 403；管理端页面与接口同时受控。
- **SQL 注入**：全部使用 PreparedStatement 参数化查询。
- **XSS**：JSP 默认使用 EL 输出并进行 HTML 转义；富文本仅公告内容按纯文本展示。
- **审计**：写操作统一记录操作日志，密码、token 等敏感参数脱敏。
- **输入校验**：服务端校验用户名、密码长度、角色、课程时间冲突、任务状态、审核意见等。

---

## 9. 已验证的测试结果

在 Tomcat 10.1.59 + MySQL 8.0.42 + JDK 21 环境完成：

| 测试项 | 结果 |
| --- | --- |
| `mvn clean package` | BUILD SUCCESS |
| 管理员 / 教师 / 学生登录与按角色跳转 | 通过 |
| 33 个 JSP 页面（含编辑页、详情页）HTTP 访问 | 全部 200 |
| 学生创建任务 → 开始 → 提交审核 | 通过 |
| 教师审核通过 / 驳回，学生查看审核意见 | 通过 |
| 驳回后重新开始、重新提交 | 通过 |
| 越权访问 `/admin/users`（学生） | 403 |
| 学生访问 `/teacher/tasks` 教师端 | 403 |
| 教师发布任务 → 学生端无编辑/删除入口 | 通过 |
| 学生直接 POST 编辑/删除教师任务 | 被 Service 拒绝，任务不变 |
| 学生直接 POST `/courses/save` | 403，课程表保持只读 |
| 教师发布/删除任务、发布/删除公告 | 通过 |
| 教师修改自己发布的任务 | 通过；标题/优先级/截止时间即时生效，状态与接收学生不变 |
| 其他教师访问/提交该任务编辑 | 404 / 被拒绝，数据不变 |
| 已通过任务再次修改 | 被 Service 与条件 UPDATE 拒绝，数据不变 |
| 教师选择学生新增/删除课程 | 通过，学生端同步只读显示 |
| 教师发布任务 → 学生开始/提交 → 教师审核通过 | 通过 |
| 未登录访问 `/tasks` | 302 跳转登录 |
| 缺少 CSRF Token 的 POST | 被拦截 |
| 管理员新增用户、停用/启用、重置密码 | 通过 |
| 角色权限保存、公告发布/删除、课程模板新增/删除 | 通过 |
| 课程时间冲突校验 | 通过（拒绝重复时段） |
| 番茄钟开始/完成、实际用时回写 | 通过 |
| 操作日志记录模块、动作、结果、耗时 | 通过 |
| 错误密码登录与业务失败写入操作日志 | `success=0`，正确操作 `success=1` |
| 匿名访问登录页后的“在线人数” | 只统计已登录会话 |
| 缺失任务 id 的详情/编辑页 | 404 错误页，标题与正文一致 |
| 缺少权限的页面 | 403 错误页，标题与正文一致 |
| 教师从管理员课程模板套用课程 | 成功生成课程，冲突时拒绝并记录失败日志 |
| 注册时重复学号、非法邮箱 | 被服务端拒绝 |
| 未开始任务直接提交审核 | 被拒绝，必须先开始 |
| 清空数据库后首次启动自动初始化演示数据 | 通过 |

---

## 10. 常见问题

**Q1：启动报“数据库未初始化，请先执行 sql/schema.sql”？**
先执行 `study-task/sql/schema.sql`，并确认连接的是 `study_task` 库。

**Q1-1：IDEA 启动报“一个或多个 listeners 启动失败”，日志含 `Table 'study_task.sys_role' doesn't exist`？**
说明当前 `study_task` 库不是本项目的 13 张表结构（常见原因是运行了旧的 Spring Boot 项目，或恢复了旧数据库）。重新执行 `study-task/sql/schema.sql` 后，在 IDEA 中停止并重新运行 Tomcat；应用首次启动会自动写入 5 个演示账号。不要同时让旧项目连接同一个 `study_task` 库。

**Q2：页面 500，日志提示 `jakarta/servlet` 找不到？**
使用了 Tomcat 8.5/9。请换 Tomcat 10.1，或按第 1 节说明迁移到 `javax.*`。

**Q3：中文乱码？**
确认数据库、连接串（`characterEncoding=UTF-8`）、JSP 页面均为 UTF-8；Tomcat 启动参数可加 `-Dfile.encoding=UTF-8`。

如果只有页头、侧栏等公共片段乱码，而用户姓名、任务标题等数据库内容正常，说明 `.jspf` 静态包含片段被按 ISO-8859-1 读取。本项目已在 `web.xml` 的 `jsp-config` 和公共片段中声明 UTF-8；若仍出现，停止 Tomcat 后删除其 `work\Catalina\localhost\study_task` 目录（JSP 编译缓存）再重新启动。

**Q4：IDEA 中 Artifact 找不到？**
先执行一次 Maven `clean package`，或在 `Project Structure → Artifacts` 中新增 `study-task:war exploded`。

**Q5：端口 8080 被占用？**
修改 Tomcat Connector 端口或 IDEA 中 Tomcat HTTP port。

**Q6：IDEA 的 Application context 显示 `/study_task`，和文档中的 `/study-task` 不一致？**
两者都能运行，代码中的链接均使用 `request.contextPath` 动态拼接。为与本文档、截图和演示地址一致，建议在 IDEA 的 Tomcat 部署页把 Application context 改为 `/study-task`，访问 `http://localhost:8080/study-task/`。

**Q7：升级后教师端 403，或启动报 `Unknown column 'publisher_id'`？**
说明数据库还是 1.2.0 结构。请执行 `study-task/sql/upgrade_v1.3_teacher_permissions.sql`（会保留原数据并补齐 13-15 号权限），退出后重新登录教师账号，使 Session 中的权限集合刷新。全新安装直接执行 `schema.sql` 即可。

---

## 11. 文档索引

- [课程设计报告（JavaWeb 版）](docs/课程设计报告-JavaWeb版.md)
- [AI 辅助说明](docs/AI辅助说明.md)
- [Git 协作说明](docs/Git协作说明.md)
- 数据库脚本：[study-task/sql/schema.sql](study-task/sql/schema.sql)

---

## 12. 版本说明

- 1.3.2：教师可修改自己发布的任务（`TODO/DOING/PENDING/REJECTED`），新增 `updatePublished` 条件更新与 `/teacher/tasks/edit` 页面；`APPROVED/CANCELED` 保持只读，接收学生与任务状态不变；新增“修改发布任务”操作日志。
- 1.3.1：全功能审计修复——任务缺失 id 返回 404、错误页状态码标题纠正；操作日志区分登录/业务失败；在线人数只统计已登录会话；恢复教师“课程模板套用”入口；注册与管理员建号校验学号唯一、邮箱/手机号格式；禁止 TODO 任务跳过“开始”直接提交审核。
- 1.3.0：新增教师端任务发布/删除、教师公告管理、教师维护学生课程表；`study_task` 增加 `publisher_id`/`origin`，学生只能编辑自建任务、课程表改为只读；新增 `task:publish`、`notice:publish`、`course:view` 权限并按角色重新映射。
- 1.2.0：Spring Boot + MyBatis-Plus + Thymeleaf 版本整体重写为 JSP + Servlet + Service + JDBC（DBUtils/DBCP2），新增 RBAC、任务审核状态机、操作日志、CSRF 与统计报表。
- 1.1.x：旧版个人学习任务管理（已归档于 `_backup`，不参与本次构建）。
