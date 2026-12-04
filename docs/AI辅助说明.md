# AI 辅助说明

> 本文件记录本项目使用 AI 辅助开发的全过程，包括提示词、AI 输出内容、组员人工修改、校验与调试记录，供课程验收与学术诚信审查使用。

---

## 1. 使用原则

1. AI 仅作为“结对编程助手”，用于生成初稿、解释报错、提供测试思路；系统架构、业务规则、验收标准由本人确定。
2. 所有 AI 生成的代码均经过逐文件阅读、编译、部署与真实 HTTP 测试，不直接作为最终成果提交。
3. AI 不参与伪造测试数据或运行结果；文中记录的测试结论均来自本机实际执行。
4. 涉及课程核心要求（JSP/Servlet/Filter/Listener/JDBC）的实现方式由本人选定，未使用 AI 建议的 Spring Boot 等替代方案。

## 2. 使用工具与模型

| 项目 | 说明 |
| --- | --- |
| 工具 | DeepSeek Harness（DSH）编码代理 |
| 模型 | deepseek-flash |
| 主要用途 | 需求拆解、数据库设计、Java/JSP 代码初稿、SQL 编写、报错分析、文档初稿 |
| 交互方式 | 在项目工作区中直接读写文件、执行 Maven 构建、启动本地 Tomcat 并用 HTTP 请求验证 |

---

## 3. 提示词记录

### P1 项目改造总要求

**提示词（摘录）**：

> 进入 javaweb-学习任务管理系统1.1 文件，按以下要求修改学习任务管理系统1.1，可在 IntelliJ IDEA 2026.2.3 的 Tomcat 启动。技术栈：视图层 JSP + EL + JSTL；控制层 Servlet 或 Spring MVC；业务层 Service；数据访问层 JDBC SQL，可使用 DBCP 连接池与 DBUtils；须使用 Filter、Listener 的实现。禁止使用 Spring Boot 等框架替代 Java Web 基础内容。数据库 MySQL。前端 HTML + CSS + JavaScript（不允许直接引入完整前后端分离框架如 Vue/React 全套项目），允许使用 jQuery/Bootstrap 等轻量库。版本管理 Git……允许使用 AI 辅助，须在项目文档中增加《AI 辅助说明》……涉及的业务要真实，有流程，有状态，有审核。补全用户、角色、任务、审核等实体及状态流转，含登录鉴权、权限过滤与操作日志监听。

**AI 输出**：技术栈对比与选型建议、三层包结构、13 张表 DDL、任务状态机、过滤器/监听器清单、实施步骤。

**人工处理**：确认本机仅有 Tomcat 10.1，决定采用 Jakarta 命名空间与 JDK 17 编译目标；否决 Spring MVC 方案，坚持纯 Servlet；补充“教师审核”角色与课程模板、公告等业务。

### P2 数据库设计

**提示词**：

> 设计 MySQL 8 数据库：用户、角色、权限、课程、任务、审核、标签、番茄钟、公告、课程模板、操作日志。任务要有 TODO/DOING/PENDING/APPROVED/REJECTED/CANCELED 状态，审核要留痕，支持软删除与分页查询。给出完整建表 SQL 和初始角色权限数据。

**AI 输出**：`sql/schema.sql` 初稿，含 13 张表、索引、外键、3 角色、12 权限、20 条角色权限映射。

**人工处理**：增加 `task_review.from_status/to_status`；为 `study_task` 增加 `reviewer_id/last_review_time/last_review_comment`；为旧库兼容增加 `DROP TABLE IF EXISTS task`；执行时修复外键重名问题。

### P3 分层代码骨架

**提示词**：

> 按 com.study.common/entity/dao/service/web 分层生成代码。DAO 用 DBUtils QueryRunner 和手写 SQL，Service 用事务模板，Servlet 用 BaseServlet 统一转发。不要用 Spring。

**AI 输出**：`PageResult`、`Tx`、`WebUtils`、`JsonUtils`、`DaoSupport`、11 个实体、13 个 DAO 类、10 个 Service、17 个 Servlet 控制器、6 个 Filter、3 个 Listener 初稿。

**人工处理**：统一异常语义；补充任务归属校验、审核行锁、课程时间冲突、至少保留一名管理员等业务规则；修正 DBUtils 事务连接用法（见 D01）。

### P4 前端页面

**提示词**：

> 用 JSP + EL + JSTL 重写全部页面，风格参考旧版但更现代。需要登录/注册、任务看板、任务列表/详情/表单、教师审核、课程表、番茄钟、统计图表、个人中心、公告，以及管理员看板、用户、角色、公告、模板、日志页面。使用统一 CSS 设计系统和 SVG 图标。

**AI 输出**：`app.css` 设计系统、`app.js` 交互、27 个 JSP（1.3.0 增至 33 个）、2 个自定义标签、公共头尾片段。

**人工处理**：调整导航与角色菜单；核对每个 Servlet 的 request 属性名；修复 EL 方法调用与 JSTL 标签路径；补充响应式断点与空状态。

### P5 测试与排错

**提示词**：

> 打包 war，部署到本机 Tomcat 10.1，使用 HTTP 请求测试三种角色登录、任务创建/提交/审核、权限拦截、CSRF、后台 CRUD，发现 500 就查日志修复。

**AI 输出**：测试脚本与请求序列、日志定位、修复建议。

**人工处理**：实际执行登录与全流程请求；确认数据库写入；修复 `DaoSupport` 事务 Bug；清库重导数据并再次验证。

### P6 文档

**提示词**：

> 编写 README、课程设计报告（JavaWeb 版）、AI 辅助说明、Git 协作说明。报告要包含需求、设计、数据库、状态机、测试与缺陷记录。

**AI 输出**：四份文档初稿。

**人工处理**：核对技术版本、测试数据、账号、路由与截图；删除与真实实现不符的描述；补充缺陷 D01–D15。

### P7 角色权限细化（1.3.0）

**提示词（用户原话，m01386）**：

> 学生端不可编辑教师发布的任务，需要前端禁用编辑按钮并在后端加权限校验，不可增删改课程表。教师端可以发布并删除任务和公告，可增删改查课程表。

**AI 输出**：数据模型扩展建议（`publisher_id`、`origin`）、教师端三个 Servlet 与页面、学生课程表只读改造、权限码 13-15、升级 SQL、前端隐藏编辑入口与 Service/DAO 双层校验。

**人工处理**：核对教师发布任务必须指定启用学生、课程必须属于该学生；确认学生直接 POST 编辑/删除教师任务时任务不变；确认学生 POST `/courses/save` 返回 403；补充教师课程/公告 CRUD 的 HTTP 实测；更新 README、报告与权限矩阵。AI 只给出方案与初稿，是否允许“学生取消教师任务”等边界由本人按业务语义确认（保留取消能力，只禁止编辑/删除）。

### P8 番茄钟自定义时长（1.3.0 补充）

**提示词（用户原话，m02176）**：

> 番茄钟专注时长改为自定义（可输入分钟数，1-99分钟），并记录到学习

**AI 输出**：将固定 15/25/45/60 选项改为 `number` 输入（`min=1`、`max=99`、默认 25）；服务端 `PomodoroService.start` 同步校验 1–99；输入时同步圆环预览；完成/提前结束后写入 `pomodoro_session.duration_min`，并计入学习统计与关联任务 `actual_min`。

**人工处理**：确认时长上限由 180 改为 99，服务端与浏览器双重限制；实测 `durationMin=1` 可开始并完成、今日专注增加 1 分钟；`durationMin=99` 可开始并取消；`durationMin=100` 被拒绝且不产生 RUNNING 记录；更新 README 功能说明与报告 F05。

### P9 全功能审计与缺陷修复（1.3.1）

**提示词（用户原话，m02268）**：

> 测试项目还有无其他未实现或未验证的功能

**AI 输出**：按“需求覆盖 → 静态代码审查 → 三角色 HTTP 冒烟 → 边界与失败路径”的顺序审计；列出缺失 id 500、错误页标题 500、操作日志失败误标成功、匿名会话计入在线数、课程模板无入口、学号/邮箱校验缺失、TODO 可跳过开始提交等问题，并给出修复建议与回归用例。

**人工处理**：逐项复现后再修复——确认旧 Tomcat 的 `work` 目录不可写导致匿名注册页 404 属环境问题，换到工作区内 CATALINA_BASE 后恢复 200；确认错误页标题问题来自手动 forward 时缺少 `jakarta.servlet.error.status_code`；用错误密码、重复套用模板分别验证日志 `success=0`；用两个登录会话验证在线数为 2、匿名会话不计数；补充注册重复学号/非法邮箱、管理员建号非法手机号、TODO 直接提交的拒绝测试。

### P10 教师发布任务支持修改（1.3.2）

**提示词（用户原话，m03026）**：

> 教师发布任务后支持修改

**AI 输出**：在 `study_task` 现有 `publisher_id/origin` 基础上增加教师编辑能力：`StudyTask.isTeacherEditable`、`TaskService.findPublished/updatePublished`、`TaskDao.updatePublished` 条件更新、`TeacherTaskServlet` 的 GET/POST `/teacher/tasks/edit`、共用 `teacher/task-form.jsp`，并补充“修改发布任务”操作日志。

**人工处理**：确定可编辑状态为 `TODO/DOING/PENDING/REJECTED`，`APPROVED/CANCELED` 只读；修改不改变接收学生与任务状态，避免教师改掉已审核通过的历史记录。教师只能编辑自己发布的任务：Service 校验 `publisher_id`，SQL 条件再次限定 `publisher_id`、`origin='TEACHER'` 与状态集合。人工核对表单预填、课程归属校验、其他教师 404、学生 403、缺失 id 404、已通过任务修改被拒、失败操作日志 `success=0`，并删除测试任务。

---

## 4. AI 输出内容清单

| 类别 | 主要文件 | AI 参与程度 |
| --- | --- | --- |
| 构建 | `pom.xml`、`.gitignore` | 初稿 |
| 数据库 | `sql/schema.sql` | 初稿 + 人工修订 |
| 公共层 | `common/*.java` | 初稿 |
| 实体 | `entity/*.java` | 初稿 |
| 数据访问 | `dao/*.java` | 初稿 + 人工修复事务 |
| 业务 | `service/*.java` | 初稿 + 人工补充规则 |
| Web | `filter/*`、`listener/*`、`servlet/*`、`web.xml` | 初稿 |
| 视图 | 33 个 JSP、`app.css`、`app.js`、标签文件 | 初稿 + 人工调整 |
| 文档 | README、报告、本说明、Git 说明 | 初稿 + 人工核对 |

---

## 5. 人工修改、校验与调试记录

### 5.1 架构与业务规则

- 将 AI 最初建议的 Spring MVC 改为纯 Servlet，原因：课程明确要求 JavaWeb 基础，且本机只有 Tomcat 10.1。
- 增加“教师”角色与审核权限，形成学生提交、教师审核的闭环。
- 规定提交审核必须有描述或预计时长；驳回意见至少 2 字；审核使用行锁与条件更新。
- 规定管理员不能停用自己、不能修改自己的角色，系统至少保留一名启用状态管理员。
- 1.3.0 增加任务来源 `origin`：学生只能编辑/删除自建任务，教师发布任务学生只读；教师端负责发布任务、发布公告与维护学生课表，学生课程表只读。前端隐藏入口只是体验优化，后端 Service 判断与 DAO 条件 UPDATE 才是权限边界。

### 5.2 代码审查

逐文件检查了以下高风险点：

1. SQL 是否全部参数化，动态排序是否存在拼接注入。
2. 事务内 DAO 是否传入同一个 `Connection`。
3. 审核状态更新是否带 `WHERE status='PENDING'`。
4. 任务编辑/删除是否校验 `student_id`。
5. 权限过滤器是否覆盖全部敏感 URL。
6. JSP 输出是否默认转义，表单是否携带 CSRF。
7. 文件上传/公告内容是否存在 XSS 风险（当前公告按纯文本展示）。
8. 教师发布任务的编辑/删除是否同时受前端、Service、DAO 三层限制；学生课程表是否只剩 GET 查看入口。
9. 失败场景是否被正确审计：登录失败、业务异常、403/404 不能记为成功；在线人数只统计已登录会话。
10. 教师修改发布任务是否同时校验发布人、`origin='TEACHER'` 与可编辑状态；接收学生与任务状态是否保持不变，避免改掉已审核历史。

### 5.3 编译与部署校验

- `mvn -DskipTests compile` 通过，74 个 Java 源文件（1.3.1 新增 `Validation` 公共校验类）。
- `mvn -DskipTests package` 生成 `study-task.war`。
- Tomcat 10.1.59 启动日志无异常，`AppContextListener` 成功初始化连接池与种子数据。
- 使用 HTTP 请求验证登录、页面渲染、权限与业务流程；1.3.0 增量脚本在已有库执行成功，权限与字段均核对。

### 5.4 调试记录

| 编号 | 问题 | 定位过程 | 修复 |
| --- | --- | --- | --- |
| D01 | 创建任务返回 500，日志 `QueryRunner requires a DataSource to be invoked in this way, or a Connection should be passed in` | 堆栈定位到 `DaoSupport.insert`，检查发现 `runner(connection)` 返回无 DataSource 的 QueryRunner，却调用了不带 Connection 的重载 | 所有 query/update/insert 按 `connection == null` 分支调用对应重载 |
| D02 | 编译报 `找不到符号 BeanHandler` | 检查 import，DBUtils 1.8.1 的类位于 `handlers` 子包 | 修正 import |
| D03 | 建表报 `Duplicate foreign key constraint name 'fk_task_course'` | 旧库残留 `task` 表，其外键名与新表冲突 | 脚本先删除旧表 |
| D04 | `source` 导入中文路径 SQL 失败 | MySQL 客户端不支持中文路径 | 用管道导入并指定 `--default-character-set=utf8mb4` |
| D05 | 控制台中文显示乱码 | PowerShell 解码问题，响应头与页面均为 UTF-8 | 确认页面 `Contains('管理看板')` 为真，非应用缺陷 |
| D06 | PowerShell 跟随重定向偶发 500 | 任务已写入，直接 GET 详情正常 | 判定为测试脚本重定向时序问题，改为手动跟随 |
| D07 | 教师访问不存在的审核任务 id 返回 500 | GET `/review/detail` 未捕获 `findForReview` 抛出的 404 业务异常 | `detail()` 捕获 `BusinessException` 并调用 `notFound`，验证返回 404 页面 |
| D08 | 页头、侧栏静态文字乱码，数据库内容正常 | `.jspf` 静态包含片段被按 ISO-8859-1 读取；Tomcat `work` 目录还缓存了旧 JSP class | `web.xml` 增加 `jsp-config/page-encoding`，片段声明 UTF-8，清理 work 后验证页头、侧栏、登录页均正常 |
| D09 | 学生/教师/管理员统计页四张 ECharts 图全部空白，统计卡片数字正常 | 内联图表脚本在页面中部执行，而 `app.js` 由 footer 在页面末尾加载，此时 `window.renderChart` 尚未定义，抛 `ReferenceError` | 4 个统计页改为 `window.addEventListener("load", ...)` 后再初始化图表；校验 `statusData` JSON、`app.js` 位于内联脚本之后、`echarts.min.js` 可访问 |
| D10 | 不存在任务 id 的详情/编辑页 500 | `TaskServlet.doGet` 未捕获 `findOwned` 的 404 业务异常 | 统一捕获 `BusinessException`，404 渲染错误页，其他回看板 |
| D11 | 404/403 错误页标题显示“500 · …” | 手动 forward 时 `jakarta.servlet.error.status_code` 为空，JSP 回退 500 | 服务端设置 `errorCode`，JSP 优先读取，标题与正文一致 |
| D12 | 错误密码登录、业务失败在日志中记为成功 | 过滤器只看 HTTP 状态码，失败登录仍为 200、业务失败为 302 | 结合 `error`/`FLASH_ERROR` 请求属性判定，实测 `success=0` |
| D13 | 匿名访问登录页会增加在线人数 | `SessionListener` 在 `sessionCreated` 计数 | 改为监听 `loginUser` 属性增删，仅统计已登录会话 |
| D14 | 管理员维护的课程模板无处套用 | 学生课表改只读后 `applyTemplate` 成为孤儿 | 教师课程页增加模板下拉与 `/teacher/courses/apply-template` |
| D15 | 注册可重复学号、邮箱格式不校验；管理员建号不校验手机号 | 各入口规则不一致，数据库未约束学号 | 新增 `Validation` 与 `existsStudentNo`，注册/建号/改资料统一校验 |

### 5.5 测试复核

- 三角色登录与角色首页跳转。
- 33 个 JSP 页面及编辑页、详情页全部返回 200；教师任务/课程/公告 6 个页面均正常。
- 学生创建→开始→提交→教师通过/驳回→重新开始全流程。
- 教师向学生发布任务→学生开始/提交→教师审核通过全流程。
- 学生越权访问后台、教师端返回 403；未登录访问任务页跳转登录；无 CSRF 的 POST 被拦截；学生直接 POST `/courses/save` 返回 403。
- 教师发布任务在学生端无编辑/删除入口，直接 POST 编辑/删除被 Service 拒绝。
- 管理员用户、角色、公告、模板、日志功能。
- 教师课程新增/删除、公告发布/删除，学生端只读课表与公告同步。
- 课程冲突校验、番茄钟结算、资料与密码修改。
- 1.3.1 回归：缺失任务 id 返回 404；404/403 错误页标题与正文一致；错误密码登录、重复套用模板日志 `success=0`；匿名会话不计在线人数；教师套用课程模板成功；注册重复学号/非法邮箱被拒绝；TODO 任务直接提交被拒绝。
- 1.3.2 回归：教师编辑页 200 且预填标题、接收学生、状态；保存后标题/优先级/截止时间在学生端同步，任务状态与接收学生不变；其他教师访问编辑页 404；学生访问 403；已通过任务修改被拒且数据不变、日志 `success=0`；缺失 id 404；测试任务删除后学生端不再显示。

---

## 6. 结论与声明

AI 在本项目中主要承担“生成初稿 + 解释报错 + 提供测试思路”的角色。系统架构、业务规则、验收标准、最终代码审查与运行验证由本人完成。AI 生成的代码并非一次可用：事务连接、依赖导入、外键冲突等问题均在实际编译与联调中暴露并修复。本说明如实记录了这些过程，未夸大 AI 能力，也未伪造测试结果。

本人承诺：本项目代码与文档已理解并能独立讲解；AI 辅助内容已在本说明中披露；提交的测试结论来自本机真实运行。

签名：李家俊  
日期：2026 年 11 月 29 日
