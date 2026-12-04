# 学习任务管理系统（JavaWeb 版）课程设计报告

- 项目名称：学业任务台 · 学习任务管理系统 1.3.2
- 作者：李家俊
- 技术路线：JSP + EL + JSTL + Servlet + Service + JDBC（DBUtils / DBCP2）
- 数据库：MySQL 8.0
- 服务器：Apache Tomcat 10.1（Jakarta EE 9+）
- 开发工具：IntelliJ IDEA 2026.2.3、Maven 3.10、JDK 21
- 完成时间：2026 年 11 月

---

## 摘要

本课题以“学生制定学习任务—执行—提交—教师审核—统计改进”为主线，设计并实现了一个基于经典 JavaWeb 三层架构的学习任务管理系统。系统视图层使用 JSP、EL 与 JSTL，控制层使用 Servlet，业务层使用 Service，数据访问层使用 JDBC 配合 DBCP2 连接池与 Commons DBUtils，数据库为 MySQL。系统包含用户、角色、权限、课程、学习任务、任务审核、番茄专注、公告、课程模板、操作日志等实体，支持学生、教师、管理员三类角色，实现了登录鉴权、RBAC 权限过滤、CSRF 防护、任务状态机、审核留痕、操作日志监听、分页查询与统计图表等功能。项目在 Tomcat 10.1 + JDK 21 + MySQL 8.0 环境下完成部署与全流程测试，验证了任务从创建、执行、提交、审核到归档的完整闭环。

**关键词**：JavaWeb；JSP；Servlet；JDBC；RBAC；任务状态机；审核流程；操作日志

---

## 1 绪论

### 1.1 课题背景

高校学生在多门课程并行推进时，普遍存在任务分散、截止时间不清、执行过程缺乏反馈等问题。普通的“待办清单”只能记录任务，无法体现“谁提交、谁审核、审核意见是什么、任务当前处于哪个阶段”。因此，需要一个具备角色分工与审核流程的学习任务管理系统：学生负责创建和执行任务，教师负责审核任务完成质量，管理员负责用户、角色、课程模板与系统审计。

原 1.1 版本采用 Spring Boot + MyBatis-Plus + Thymeleaf，虽然开发效率高，但隐藏了 Servlet、Filter、Listener、JSP 等 JavaWeb 基础机制，不符合本课程“使用 JavaWeb 基础技术完成系统”的要求。本次改造将原有单体应用整体重写为 JSP + Servlet + Service + JDBC 架构，保留并扩展了原有业务。

### 1.2 设计目标

1. 使用 JSP + EL + JSTL 完成服务端渲染，不引入 Vue/React 等完整前后端分离框架。
2. 使用 Servlet 作为控制器，Service 承载业务，JDBC 手写 SQL 完成数据访问。
3. 必须使用 Filter 与 Listener：实现编码、鉴权、权限、CSRF、缓存控制、操作日志过滤，以及应用上下文初始化、会话监听。
4. 业务真实、有流程、有状态、有审核：任务具备明确状态机，审核结果留痕，权限随角色变化。
5. 能在 IntelliJ IDEA 中配置 Tomcat 10.1 启动，并能打包为 WAR 部署。
6. 具备完整文档与可追溯的 Git 提交记录。

### 1.3 技术选型

| 层次 | 选型 | 理由 |
| --- | --- | --- |
| 视图 | JSP + EL + JSTL | 课程要求的服务端渲染方案，便于展示 JavaWeb 基础 |
| 控制器 | Servlet 6.0 | 直接体现请求分发、会话、过滤器链 |
| 业务 | 自定义 Service + 事务模板 | 事务边界清晰，避免业务逻辑散落在 Servlet |
| 数据访问 | DBUtils + DBCP2 + 手写 SQL | 简化 JDBC 样板代码，同时保留 SQL 可控性 |
| 数据库 | MySQL 8.0 | 课程常用，支持事务、行锁、窗口函数 |
| 前端 | HTML/CSS/原生 JS + ECharts | 轻量、无框架依赖，满足图表展示 |
| 安全 | BCrypt + Session + CSRF + RBAC | 覆盖认证、授权与常见 Web 攻击防护 |
| 构建 | Maven WAR | 与 IDEA Tomcat 部署方式一致 |

---

## 2 需求分析

### 2.1 角色与职责

| 角色 | 职责 |
| --- | --- |
| 学生（STUDENT） | 查看只读课程表；创建、编辑、开始、提交、撤回、取消、删除自建任务；执行教师发布的任务但不能编辑/删除；查看审核意见；使用番茄钟；查看个人统计；维护个人资料 |
| 教师（TEACHER） | 向指定学生发布任务并删除自己发布的任务；发布、编辑、删除自己发布的公告；选择学生维护其课程表；查看待审核队列；审核通过或驳回并填写意见；查看审核记录、审核统计与学生排名 |
| 管理员（ADMIN） | 管理用户与状态、重置密码；配置角色权限；管理公告；维护课程模板；查看操作日志与管理看板；具备全部业务权限 |

### 2.2 功能需求

| 编号 | 功能 | 说明 |
| --- | --- | --- |
| F01 | 登录/注册/退出 | 用户名密码登录，学生自助注册，退出销毁会话 |
| F02 | 任务管理 | 学生自建任务 CRUD、状态流转、标签、课程关联、分页与组合筛选；教师发布、修改并删除自己发布的任务 |
| F03 | 任务审核 | 教师查看待审核任务，通过/驳回，填写审核意见，历史留痕 |
| F04 | 课程表 | 教师选择学生维护课程（周视图、节次、周次、颜色、时间冲突校验）；学生端只读 |
| F05 | 番茄专注 | 自定义 1–99 分钟倒计时、开始/完成/取消、到期自动结算、记入学习统计并回写任务实际用时 |
| F06 | 统计分析 | 学生任务/专注统计，教师审核统计，管理员全局统计与图表 |
| F07 | 公告 | 管理员发布、编辑、删除、置顶；教师发布/编辑/删除自己的公告；前台展示 |
| F08 | 用户与角色 | 用户增改、停用/启用、重置密码；角色权限矩阵 |
| F09 | 操作日志 | 记录写操作的操作人、模块、动作、URI、参数、IP、结果、耗时 |
| F10 | 个人中心 | 修改资料、修改密码、查看个人概览 |
| F11 | 任务来源与只读控制 | `origin` 区分学生自建/教师发布；教师任务学生只读，前后端双重校验 |

### 2.3 非功能需求

- **安全性**：密码 BCrypt 散列；Session 登录态；CSRF Token；RBAC 权限过滤；SQL 参数化；输出转义。
- **可靠性**：连接池管理连接；业务事务失败回滚；审核使用行锁与条件更新防止并发重复审核。
- **易用性**：统一设计系统、响应式布局、状态颜色与图标一致、表单错误提示明确。
- **可维护性**：三层分层、实体/DAO/Service/Servlet 职责单一、SQL 集中在 DAO。
- **可部署性**：标准 WAR，支持 IDEA Tomcat 与独立 Tomcat 部署。

### 2.4 用例概述

```mermaid
flowchart LR
    S((学生)) --> U1[创建任务]
    S --> U2[开始/提交任务]
    S --> U3[查看审核意见]
    S --> U4[只读课程表/番茄钟]
    T((教师)) --> U5[审核任务]
    T --> U10[发布/删除任务]
    T --> U11[维护学生课表]
    T --> U12[发布/删除公告]
    T --> U6[查看审核统计]
    A((管理员)) --> U7[用户管理]
    A --> U8[角色权限]
    A --> U9[公告/模板/日志]
    U2 --> U5
    U5 --> U3
```

---

## 3 系统设计

### 3.1 总体架构

```mermaid
flowchart TB
    B[浏览器] --> F[Filter 链<br/>Encoding → OperationLog → Csrf → Auth → Permission → NoCache]
    F --> C[Servlet 控制器]
    C --> S[Service 业务层]
    S --> D[DAO 数据访问层<br/>DBUtils + 手写 SQL]
    D --> P[DBCP2 连接池]
    P --> DB[(MySQL 8.0)]
    C --> V[JSP + EL + JSTL]
    L[Listener<br/>AppContext / Session] -.初始化.-> P
    L -.种子数据.-> DB
```

请求处理顺序：

1. `EncodingFilter` 统一 UTF-8。
2. `OperationLogFilter` 记录写操作耗时与结果。
3. `CsrfFilter` 生成/校验 Token。
4. `AuthFilter` 校验登录态。
5. `PermissionFilter` 按 URL 前缀校验权限。
6. `NoCacheFilter` 禁止页面缓存。
7. Servlet 调用 Service，Service 通过 DAO 访问数据库，最终转发 JSP。

### 3.2 模块划分

| 包 | 职责 |
| --- | --- |
| `com.study.common` | 分页、事务模板、业务异常、Web 工具、密码、JSON、日期格式化 |
| `com.study.entity` | 11 个实体类，承载表字段与展示辅助方法 |
| `com.study.dao` | 13 个 DAO 类（含 `DaoSupport`、`LocalBeanProcessor` 基础设施），全部使用 PreparedStatement 参数化 SQL |
| `com.study.service` | 认证、用户、任务、审核、课程、专注、统计、公告、日志、角色 |
| `com.study.web.filter` | 6 个过滤器 |
| `com.study.web.listener` | 应用上下文、会话监听、演示数据初始化 |
| `com.study.web.servlet` | 20 个 Servlet 控制器 + `BaseServlet` |
| `webapp/WEB-INF/views` | 33 个 JSP 页面与 6 个公共片段（含 teacher/ 教师端 6 页） |
| `webapp/WEB-INF/tags` | 任务卡片、分页标签 |

### 3.3 数据库设计

#### 3.3.1 实体关系

```mermaid
erDiagram
    SYS_ROLE ||--o{ SYS_USER : has
    SYS_ROLE ||--o{ SYS_ROLE_PERMISSION : grants
    SYS_PERMISSION ||--o{ SYS_ROLE_PERMISSION : granted
    SYS_USER ||--o{ COURSE : owns
    SYS_USER ||--o{ STUDY_TASK : creates
    SYS_USER ||--o{ STUDY_TASK : publishes
    COURSE ||--o{ STUDY_TASK : contains
    STUDY_TASK ||--o{ TASK_REVIEW : reviewed
    SYS_USER ||--o{ TASK_REVIEW : reviews
    STUDY_TASK ||--o{ TASK_TAG : tagged
    TAG ||--o{ TASK_TAG : maps
    SYS_USER ||--o{ POMODORO_SESSION : focuses
    SYS_USER ||--o{ NOTICE : publishes
    SYS_USER ||--o{ OPERATION_LOG : operates
```

#### 3.3.2 数据表说明

| 表 | 作用 | 关键字段 |
| --- | --- | --- |
| `sys_role` | 角色 | code、name |
| `sys_permission` | 权限点 | code、name、module |
| `sys_role_permission` | 角色权限关联 | role_id、permission_id |
| `sys_user` | 用户 | username、password(BCrypt)、real_name、student_no、role_id、status、last_login_time |
| `course` | 学生课程 | student_id、name、teacher、location、day_of_week、start_section、end_section、weeks、color |
| `course_template` | 公共课程模板 | 同课程字段 + created_by |
| `study_task` | 学习任务 | student_id、publisher_id、origin(STUDENT/TEACHER)、course_id、title、description、priority、status、plan_date、due_time、estimate_min、actual_min、submit_time、finish_time、reviewer_id、last_review_comment、deleted |
| `task_review` | 审核记录 | task_id、student_id、reviewer_id、action、from_status、to_status、comment |
| `tag` / `task_tag` | 标签与任务标签 | user_id、name、color / task_id、tag_id |
| `pomodoro_session` | 番茄专注 | user_id、task_id、start_time、end_time、duration_min、status |
| `notice` | 公告 | title、content、type、pinned、status、publisher_id |
| `operation_log` | 操作日志 | user_id、username、role_code、module、action、method、uri、params、ip、status_code、success、duration_ms |

数据库使用 utf8mb4，外键约束保证引用完整性；任务采用软删除字段 `deleted`，审核记录只追加不修改，满足审计要求。

### 3.4 任务状态机设计

```mermaid
stateDiagram-v2
    [*] --> TODO: 创建
    TODO --> DOING: 开始
    TODO --> PENDING: 提交审核
    DOING --> PENDING: 提交审核
    REJECTED --> PENDING: 重新提交
    REJECTED --> DOING: 重新开始
    PENDING --> DOING: 撤回
    PENDING --> APPROVED: 通过
    PENDING --> REJECTED: 驳回
    TODO --> CANCELED: 取消
    DOING --> CANCELED: 取消
    REJECTED --> CANCELED: 取消
    APPROVED --> [*]
    CANCELED --> [*]
```

状态流转通过 Service 的 `transition` 模板和 DAO 的条件 UPDATE 实现。例如开始任务：

```sql
UPDATE study_task
SET status = 'DOING', update_time = NOW()
WHERE id = ? AND student_id = ? AND status = 'TODO' AND deleted = 0
```

若影响行数为 0，说明状态已被其他请求改变，Service 抛出“当前状态不允许该操作”。

### 3.5 权限设计

`PermissionFilter` 将 URL 前缀映射为权限编码：

| URL 前缀 | 权限 |
| --- | --- |
| `/admin/dashboard` | `admin:dashboard` |
| `/admin/users` | `admin:user` |
| `/admin/roles` | `admin:role` |
| `/admin/notices` | `admin:notice` |
| `/admin/templates` | `admin:course` |
| `/admin/logs` | `admin:log` |
| `/teacher/tasks` | `task:publish` |
| `/teacher/courses` | `course:manage` |
| `/teacher/notices` | `notice:publish` |
| `/review` | `task:review` |
| `/tasks` | `task:manage` |
| `/courses` | `course:view` |
| `/pomodoro` | `pomodoro:use` |
| `/stats` | `stats:view` |
| `/profile` | `profile:manage` |

角色与权限映射（种子数据）：

| 角色 | 权限编码 |
| --- | --- |
| ADMIN | 1-15 全部权限 |
| TEACHER | `task:review`、`course:manage`、`stats:view`、`profile:manage`、`task:publish`、`notice:publish`、`course:view` |
| STUDENT | `task:manage`、`pomodoro:use`、`stats:view`、`profile:manage`、`course:view` |

用户登录时，`AuthService` 联表加载角色权限集合写入 Session；过滤器只读取 Session 中的权限集合，避免每次请求查库。管理员修改角色权限后，用户重新登录即可生效。

---

## 4 详细设计

### 4.1 过滤器链

| 过滤器 | 作用 |
| --- | --- |
| `EncodingFilter` | 请求/响应 UTF-8 |
| `OperationLogFilter` | 记录非 GET 写操作，异常记 500，密码/token 脱敏 |
| `CsrfFilter` | 每会话生成 Token；非 GET 校验参数或请求头 |
| `AuthFilter` | 白名单放行；未登录跳转登录并携带 redirect；Ajax 返回 401 |
| `PermissionFilter` | URL 前缀映射权限；不足返回 403 页面或 JSON |
| `NoCacheFilter` | 页面禁止缓存，静态资源除外 |

### 4.2 监听器

- `AppContextListener`：读取 `db.properties`，创建 DBCP2 连接池，校验表结构，初始化 `AppContext`（聚合 DAO 与 Service），首次启动写入演示数据，应用销毁时关闭连接池。
- `SessionListener`：维护在线会话计数，会话销毁时记录日志。
- `DataInitializer`：事务写入演示用户、课程、标签、任务、审核、专注、公告、模板与初始化日志。

### 4.3 任务创建流程

```mermaid
sequenceDiagram
    participant 学生
    participant TaskServlet
    participant TaskService
    participant TaskDao
    participant DB
    学生->>TaskServlet: POST /tasks（标题/课程/优先级/截止）
    TaskServlet->>TaskService: create(...)
    TaskService->>TaskService: 校验标题、课程归属、标签归属
    TaskService->>DB: Tx 开启事务
    TaskService->>TaskDao: insert(conn, task)
    TaskDao->>DB: INSERT INTO study_task
    TaskService->>TaskDao: replaceTaskTags(conn, id, tags)
    TaskService->>DB: COMMIT
    TaskServlet-->>学生: 302 /tasks/detail?id=...
```

### 4.4 审核流程与并发控制

```mermaid
sequenceDiagram
    participant 教师
    participant ReviewServlet
    participant ReviewService
    participant TaskDao
    participant ReviewDao
    participant DB
    教师->>ReviewServlet: POST /review/approve（id, comment）
    ReviewServlet->>ReviewService: approve(id, reviewer, comment)
    ReviewService->>DB: BEGIN
    ReviewService->>TaskDao: findByIdForUpdate(conn, id)
    TaskDao->>DB: SELECT ... FOR UPDATE
    ReviewService->>ReviewService: 校验 status == PENDING
    ReviewService->>TaskDao: approve(conn, id, reviewerId, comment)
    TaskDao->>DB: UPDATE ... WHERE status='PENDING'
    ReviewService->>ReviewDao: insert(conn, task_review)
    ReviewService->>DB: COMMIT
    ReviewServlet-->>教师: 返回任务详情与审核结果
```

通过 `SELECT ... FOR UPDATE` 锁定任务行，再用 `WHERE status = 'PENDING'` 条件更新；若两位教师同时审核，后提交者影响行数为 0，事务回滚并提示“任务状态已被其他审核人处理”，从而避免重复审核。

### 4.5 统计设计

`StatsDao` 使用 `GROUP BY`、`DATE()` 与日期序列补齐生成统计数据；Service 将结果组装为 ECharts 可用的 JSON：

- 状态分布：`[{name:'待办',value:3}, ...]`
- 近 N 天完成趋势：`{labels:['11-18',...], values:[2,...]}`
- 课程专注时长：`[{name:'JavaWeb',total:120}, ...]`
- 学生排名：按审核通过数与专注分钟排序。

### 4.6 事务与数据访问

`Tx.run(dataSource, work)` 统一管理事务：设置 `autoCommit=false`，成功提交，异常回滚，最终恢复连接。DAO 统一继承 `DaoSupport`，通过 `QueryRunner` 执行参数化 SQL，并用自定义 `LocalBeanProcessor` 支持 `LocalDate/LocalDateTime` 映射。

开发中曾出现一个关键缺陷：事务内调用 `QueryRunner` 时未把 `Connection` 传入重载方法，导致 DBUtils 抛出“QueryRunner requires a DataSource”。修复方式是所有查询/更新/插入按 `connection == null` 分支选择带连接或不带连接的重载。该问题在全流程测试中被发现并修复，说明真实联调测试的必要性。

---

## 5 系统实现

### 5.1 登录鉴权

`LoginServlet` 校验参数后调用 `AuthService.login`，成功后：

1. 保存旧 Session 的 CSRF Token；
2. `session.invalidate()` 防止会话固定；
3. 创建新 Session，写入 `loginUser` 与 `permissions`；
4. 按角色跳转：管理员→管理看板，教师→审核工作台，学生→任务看板。

### 5.2 任务状态流转

`TaskService.transition` 先校验任务归属，再在事务中执行条件更新；`submit` 额外要求任务描述非空或预计时长大于 0；`update` 仅允许 `TODO/DOING/REJECTED`；`delete` 仅允许 `TODO/REJECTED/CANCELED` 并软删除。学生自建任务写入 `publisher_id=student_id、origin='STUDENT'`，教师发布任务写入 `publisher_id=teacher_id、origin='TEACHER'`。

### 5.3 审核留痕

每次通过/驳回都在同一事务写入 `task_review`，记录 `from_status`、`to_status`、审核人、意见与时间；任务表同时保存 `reviewer_id`、`last_review_time`、`last_review_comment`，详情页按时间线展示全部审核记录。

### 5.4 教师发布与只读控制

教师端 `TeacherTaskServlet` 面向指定学生发布任务，`TeacherCourseServlet` 选择学生后维护其课程表，`TeacherNoticeServlet` 只允许操作自己发布的公告。教师发布任务时：

1. 校验接收学生存在、角色为 STUDENT 且处于启用状态；
2. 关联课程必须属于该学生；
3. 任务写入 `publisher_id` 与 `origin='TEACHER'`，初始状态为 `TODO`。

学生端 `task-detail.jsp`、`task-list.jsp` 与 `task-card.tag` 读取 `task.teacherPublished` 隐藏编辑/删除入口；即使绕过前端直接 POST，`TaskService.update/delete` 也会抛出“该任务由教师发布，学生不能编辑/删除”，`TaskDao.updateBasic/softDelete` 的 SQL 条件中再限定 `origin='STUDENT'`，形成三层防护。学生课程表页面只保留查看能力，`CourseServlet` 对任何非空路径或 POST 请求返回 403。

教师发布后仍可维护自己发布的任务：`TaskService.findPublished` 同时校验任务存在、`origin='TEACHER'` 与 `publisher_id`；`updatePublished` 允许 `TODO/DOING/PENDING/REJECTED` 四种状态，保留接收学生与任务状态，只更新课程、标题、描述、优先级、计划/截止时间与预计时长。`TaskDao.updatePublished` 的 SQL 再限定 `publisher_id`、`origin='TEACHER'` 与状态集合，避免并发下任务已被审核通过却仍被改写。`APPROVED` 与 `CANCELED` 属于历史终态，页面隐藏编辑入口，Service 与 SQL 双重拒绝；教师仍可删除自己发布的任务。

### 5.5 权限过滤

`PermissionFilter` 在 `AuthFilter` 之后执行，读取 Session 权限集合；对 Ajax 请求返回 403 JSON，对页面请求转发统一错误页。学生访问 `/admin/users`、`/review`、`/teacher/tasks` 均被拦截。

### 5.6 操作日志

`OperationLogFilter` 在请求完成后读取响应状态，结合 `User`、请求方法、URI、脱敏参数、IP、耗时写入 `operation_log`；日志写入失败只记录容器日志，不影响主业务。后台日志页支持按模块、关键字、成功/失败筛选，并可按保留天数清理。

### 5.7 前端实现

前端使用统一设计系统 `app.css`：靛蓝主色、卡片化布局、状态 Pill、响应式断点；`app.js` 负责 flash 自动消失、危险操作确认、防重复提交、番茄钟倒计时与 ECharts 统一渲染；JSP 通过 JSTL 标签与 EL 完成服务端渲染，表单均携带 CSRF Token。

---

## 6 系统测试

### 6.1 测试环境

| 项目 | 版本 |
| --- | --- |
| 操作系统 | Windows 11 |
| JDK | 21.0.12 |
| Maven | 3.10.0 |
| MySQL | 8.0.42 |
| Tomcat | 10.1.59 |
| 浏览器 | Chrome / Edge |

### 6.2 功能测试用例

| 编号 | 用例 | 预期 | 结果 |
| --- | --- | --- | --- |
| T01 | admin/admin123 登录 | 进入管理看板 | 通过 |
| T02 | teacher01 登录 | 进入审核工作台 | 通过 |
| T03 | student01 登录 | 进入任务看板 | 通过 |
| T04 | 学生创建任务并提交 | 状态变为待审核 | 通过 |
| T05 | 教师审核通过 | 状态变为已通过并生成审核记录 | 通过 |
| T06 | 教师驳回并填写意见 | 学生看到驳回意见 | 通过 |
| T07 | 驳回后重新开始 | 状态变为进行中 | 通过 |
| T08 | 学生访问管理后台 | 403 | 通过 |
| T09 | 未登录访问任务页 | 302 跳登录 | 通过 |
| T10 | 缺失 CSRF Token 的 POST | 被拦截，不写库 | 通过 |
| T11 | 管理员新增用户/停用/重置密码 | 操作成功，新密码可登录 | 通过 |
| T12 | 角色权限保存 | 权限矩阵更新 | 通过 |
| T13 | 公告发布/删除 | 前台展示同步变化；教师只能删除自己发布的公告 | 通过 |
| T14 | 课程时间冲突 | 拒绝保存并提示 | 通过 |
| T15 | 番茄钟自定义 1–99 分钟、开始/完成 | 1/99 分钟可开始，100 被拒绝；完成状态与实际用时回写 | 通过 |
| T16 | 操作日志查询 | 可按关键字筛出审核记录 | 通过 |
| T17 | 33 个 JSP 页面访问 | 全部 200 | 通过 |
| T18 | 清库后首次启动 | 自动初始化演示数据 | 通过 |
| T19 | 教师向学生发布任务 | 任务带 `origin=TEACHER`、发布人，学生看板可见 | 通过 |
| T20 | 学生查看教师发布任务 | 无编辑/删除入口，显示来源与发布人 | 通过 |
| T21 | 学生直接 POST 编辑/删除教师任务 | Service 拒绝，任务标题与状态不变 | 通过 |
| T22 | 学生直接 POST `/courses/save` | 403，课程表无新增 | 通过 |
| T23 | 教师维护学生课表 | 新增、编辑、删除成功，学生端只读同步 | 通过 |
| T24 | 教师发布/删除公告 | 成功，学生端公告页可见/消失 | 通过 |
| T25 | 教师发布任务 → 学生开始/提交 → 教师审核 | 状态 `TODO→DOING→PENDING→APPROVED`，审核留痕 | 通过 |
| T26 | 不存在的任务 id 访问详情/编辑页 | 404 错误页，标题与正文均为 404 | 通过 |
| T27 | 错误密码登录、重复套用课程模板 | 操作日志 `success=0`；正确登录/操作 `success=1` | 通过 |
| T28 | 匿名访问登录页后的在线人数 | 只统计已登录会话，匿名会话不计入 | 通过 |
| T29 | 教师从管理员课程模板套用课程 | 成功生成课程；重复时段被拒绝并记录失败日志 | 通过 |
| T30 | 注册重复学号、非法邮箱；管理员建号非法手机号 | 服务端拒绝并保留表单 | 通过 |
| T31 | TODO 任务直接 POST 提交审核 | 被拒绝，必须先“开始”进入 DOING | 通过 |
| T32 | 教师修改自己发布的任务 | 编辑页预填正确；标题/优先级/截止时间保存后学生端同步，状态与接收学生不变；其他教师 404、学生 403；已通过任务修改被拒绝并记录失败日志 | 通过 |

### 6.3 缺陷记录

| 缺陷 | 现象 | 原因 | 修复 |
| --- | --- | --- | --- |
| D01 | 创建任务 500 | 事务内 QueryRunner 未传 Connection | 按 connection 分支调用重载 |
| D02 | `BeanHandler` 编译失败 | import 包名错误 | 改为 `org.apache.commons.dbutils.handlers.BeanHandler` |
| D03 | 建表外键重名 | 旧版 `task` 表残留 `fk_task_course` | 脚本先 `DROP TABLE IF EXISTS task` |
| D04 | 中文路径 source 失败 | MySQL 客户端不支持中文路径 | 使用管道导入并指定 utf8mb4 |
| D05 | 审核详情访问不存在任务返回 500 | `findForReview` 的业务异常在 GET 中未捕获 | 捕获 `BusinessException` 并渲染 404 页面 |
| D06 | 页头/侧栏静态文字乱码 | `.jspf` 片段按 ISO-8859-1 读取，且 work 目录存在旧 JSP 缓存 | 配置 `jsp-config` UTF-8、片段声明编码，清理缓存后验证 |
| D07 | 统计页图表区域空白 | 内联图表脚本先于 footer 的 `app.js` 执行，`renderChart` 未定义 | 改为 `load` 事件后初始化，校验脚本顺序与图表数据 |
| D08 | 访问不存在的任务 id 返回 500 | `TaskServlet.doGet` 未捕获 `findOwned` 抛出的 404 业务异常 | 统一捕获 `BusinessException`，404 渲染错误页，其他回看板 |
| D09 | 错误密码登录、业务失败在日志中显示成功 | `OperationLogFilter` 只看 HTTP 状态码，登录失败仍渲染 200 / 业务失败 302 | 结合 `error` 请求属性与 `FLASH_ERROR` 标记判定失败；实测 `success=0` |
| D10 | 未登录访问登录页后在线人数增加 | `SessionListener` 在 `sessionCreated` 计数，匿名会话也被统计 | 改为监听 `loginUser` 属性增删，只统计已登录会话 |
| D11 | 404/403 错误页标题显示 500 | 手动 forward 时 `jakarta.servlet.error.status_code` 为空，JSP 回退为 500 | 服务端显式设置 `errorCode`，JSP 优先读取，标题与正文一致 |
| D12 | 管理员维护的课程模板无入口套用 | 学生课表改只读后，`applyTemplate` 成为孤儿功能 | 教师课程页增加模板下拉与套用接口，复用冲突校验 |
| D13 | 注册/管理员建号可重复学号，邮箱格式不校验 | 各入口校验规则不一致，数据库未约束学号 | 新增 `Validation` 公共校验与 `existsStudentNo`，注册/建号/改资料统一校验 |

### 6.4 测试结论

系统功能完整，权限边界清晰，任务状态机与审核流程符合设计；在越权访问、CSRF、重复时段、缺失 id、失败操作审计等场景下均能正确拦截。1.3.1 全功能审计又修复了错误页状态码、日志成功标记、在线人数口径、课程模板入口与账号字段校验等 6 类问题，并补充 6 个回归用例。页面在 1366×768 与 1920×1080 分辨率下布局正常；ECharts 图表已通过脚本顺序与数据 JSON 校验，受本机沙箱限制未完成浏览器截图复核。

---

## 7 部署与运行

### 7.1 数据库初始化

```bash
mysql -uroot -p < study-task/sql/schema.sql
```

### 7.2 构建

```bash
cd study-task
mvn clean package
```

### 7.3 IDEA 配置

1. 以 Maven 项目打开 `study-task/pom.xml`；
2. Project SDK 选择 JDK 17/21；
3. `Run → Edit Configurations → Tomcat Server → Local`；
4. Deployment 添加 `study-task:war exploded`，Application context 设为 `/study-task`；
5. 启动后访问 `http://localhost:8080/study-task/login`。

### 7.4 独立 Tomcat 部署

将 `target/study-task.war` 复制到 `webapps`，启动 Tomcat，访问 `/study-task/login`。

---

## 8 总结与展望

### 8.1 总结

本项目完成了从 Spring Boot 到经典 JavaWeb 的整体重写，覆盖了 JSP/EL/JSTL、Servlet、Service、JDBC、连接池、Filter、Listener、Session、RBAC、CSRF、事务与行锁、ECharts 等知识点。系统不是简单的增删改查，而是围绕“任务生命周期 + 教师审核 + 权限隔离 + 操作审计”构建了可运行的业务闭环。在角色细化阶段，进一步把任务来源（学生自建/教师发布）与课程维护职责纳入数据模型和后端校验，避免了“仅隐藏按钮”的伪权限控制。通过真实部署与全流程测试，发现并修复了事务连接、外键冲突、依赖导入、JSP 编码等问题，验证了分层设计与状态机的有效性。

### 8.2 不足与展望

- 审核目前为单级审核，后续可扩展为“导师—院系”多级审核流。
- 统计为实时查询，数据量大时可引入定时汇总表。
- 可增加邮件/站内信通知、附件上传、任务评论与导出功能。
- 可补充自动化测试（JUnit + Mockito）与 CI 构建。

---

## 参考文献

1. 孙卫琴. Tomcat 与 Java Web 开发技术详解[M]. 北京: 电子工业出版社.
2. 李兴华. Java Web 开发实战经典[M]. 北京: 清华大学出版社.
3. MySQL 8.0 Reference Manual[EB/OL]. https://dev.mysql.com/doc/refman/8.0/en/
4. Jakarta Servlet Specification 6.0[EB/OL]. https://jakarta.ee/specifications/servlet/6.0/
5. Apache Commons DbUtils User Guide[EB/OL]. https://commons.apache.org/proper/commons-dbutils/

---

## 附录 A 演示账号

| 账号 | 密码 | 角色 |
| --- | --- | --- |
| admin | admin123 | 管理员 |
| teacher01 | 123456 | 教师 |
| teacher02 | 123456 | 教师 |
| student01 | 123456 | 学生 |
| student02 | 123456 | 学生 |

## 附录 B 主要路由

| 路由 | 功能 |
| --- | --- |
| `/login`、`/register`、`/logout` | 认证 |
| `/home` | 角色首页分发 |
| `/tasks`、`/tasks/list`、`/tasks/detail`、`/tasks/new`、`/tasks/edit` | 任务 |
| `/review`、`/review/list`、`/review/detail` | 审核 |
| `/teacher/tasks`、`/teacher/tasks/new`、`/teacher/tasks/delete` | 教师发布/删除任务 |
| `/teacher/courses`、`/teacher/courses/new`、`/teacher/courses/edit`、`/teacher/courses/save`、`/teacher/courses/delete` | 教师维护学生课表 |
| `/teacher/notices`、`/teacher/notices/new`、`/teacher/notices/edit`、`/teacher/notices/save`、`/teacher/notices/delete` | 教师公告 |
| `/courses` | 学生只读课程表 |
| `/pomodoro` | 番茄专注 |
| `/stats` | 统计 |
| `/profile` | 个人中心 |
| `/notices` | 公告 |
| `/admin/dashboard`、`/admin/users`、`/admin/roles`、`/admin/notices`、`/admin/templates`、`/admin/logs` | 后台管理 |
