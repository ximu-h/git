# Git 协作说明

> 本文档说明本项目的版本管理方式、分支模型、提交规范、成员协作流程与远程仓库使用方式。

---

## 1. 仓库概况

- 仓库根目录：`javaweb-学习任务管理系统1.1/`
- 主分支：`main`
- 提交作者：李家俊 `<lijiajun@example.com>`
- 提交时间：2026-11-20 至 2026-11-29
- 忽略规则：`.gitignore` 排除 `target/`、`*.war`、`.idea/`、`video/`、日志与临时文件

本项目为个人课程设计，全部代码由李家俊独立完成并提交。若课程要求按小组形式提交，可按第 6 节的“小组扩展方式”，将不同模块的后续提交分配给组员，并使用各自的 Git 用户名与邮箱，保持“每人独立提交、提交信息清晰”的要求。

---

## 2. 分支模型

采用简化版 Git Flow：

| 分支 | 用途 | 生命周期 |
| --- | --- | --- |
| `main` | 可交付、可部署的稳定版本 | 长期 |
| `develop` | 日常集成分支 | 长期 |
| `feature/*` | 单个功能开发，如 `feature/task-review` | 合并后删除 |
| `fix/*` | 缺陷修复，如 `fix/dbutils-connection` | 合并后删除 |
| `docs/*` | 文档更新 | 合并后删除 |

合并规则：

1. 功能开发从 `develop` 拉出 `feature/*`；
2. 完成后提交 Pull Request / Merge Request；
3. 至少一次自测通过后合并到 `develop`；
4. 版本验收通过后，`develop` 合并到 `main` 并打标签。

---

## 3. 提交规范

采用 Conventional Commits：

```text
<type>(<scope>): <subject>

<body 可选>
```

常用 type：

| type | 含义 |
| --- | --- |
| feat | 新功能 |
| fix | 缺陷修复 |
| refactor | 重构（不改变行为） |
| docs | 文档 |
| style | 格式调整 |
| test | 测试 |
| chore | 构建、依赖、配置 |

示例：

```text
feat(task): 实现任务提交审核与状态机流转
fix(dao): 修复事务内 QueryRunner 未传 Connection 的问题
docs: 补充 AI 辅助说明与测试记录
```

要求：

- 标题不超过 50 字，使用祈使句；
- 一次提交只做一件事；
- 不提交编译产物、IDE 配置、密码与密钥；
- 提交前执行 `mvn -q -DskipTests package` 或至少 `mvn -q -DskipTests compile`。

---

## 4. 实际提交记录

本项目按“构建 → 数据库 → 公共层 → 数据访问 → 业务 → Web 基础设施 → 控制器 → 视图 → 文档”的顺序组织提交，便于回溯：

| 序号 | 提交哈希 | 提交信息 | 主要内容 |
| --- | --- | --- | --- |
| 1 | `95e38596` | `chore: 初始化 Maven WAR 工程与忽略规则` | `pom.xml`、`.gitignore` |
| 2 | `9f7d02bd` | `feat(db): 建立用户角色任务审核等 13 张表与初始权限` | `sql/schema.sql` |
| 3 | `2c945656` | `feat(domain): 添加实体模型、分页事务与 Web 公共组件` | `common/`、`entity/` |
| 4 | `e170d0d6` | `feat(dao): 使用 DBUtils 实现数据访问层与动态查询` | `dao/` |
| 5 | `c483c8f8` | `feat(service): 实现任务状态机、审核与统计分析业务` | `service/` |
| 6 | `db42ace2` | `feat(web): 添加鉴权权限 CSRF 日志过滤器与监听器` | `filter/`、`listener/`、`web.xml`、`db.properties` |
| 7 | `ad392e23` | `feat(web): 实现 Servlet 控制器与角色路由` | `servlet/`、`AppContext.java` |
| 8 | `66889be4` | `feat(ui): 完成 JSP 视图、设计系统与交互脚本` | `webapp/` |
| 9 | `957ac6c2` | `docs: 补充 README、课程设计报告、AI 辅助与 Git 说明` | `README.md`、`docs/` |
| 10 | `a93d1d3f` | `chore: 添加文档导出辅助脚本并整理交付` | `tools/` |
| 11 | `e10ffe6f` | `docs: 记录实际提交哈希` | `docs/Git协作说明.md` |
| 12 | `e6aa6f16` | `docs: 校正模块数量与交付说明` | `README.md`、报告、AI 说明 |
| 13 | `895814ea` | `fix(review): 审核详情不存在任务返回404` | `ReviewServlet.java`、缺陷记录 |
| 14 | `a1d39922` | `docs: 补充修复提交记录` | `docs/Git协作说明.md` |
| 15 | `bdf8c6e4` | `docs: 补充数据库初始化排错说明` | README 的 Q1-1、Q6 |
| 16 | `dc2de3d9` | `fix(ui): 修复JSP公共片段中文乱码` | `web.xml`、4 个公共片段、缺陷记录 |
| 17 | `0c5b2744` | `feat(auth): 细分教师发布任务与学生只读课程权限` | `publisher_id/origin`、3 个教师 Servlet、教师页面、权限 13-15、升级 SQL |
| 18 | `040ae620` | `docs: 同步1.3.0教师权限说明与版本号` | README、报告、AI 说明、版本号 1.3.0 |
| 19 | `4418f939` | `fix(ui): 修复统计图表脚本加载顺序` | 4 个统计页改为 load 后初始化图表 |
| 20 | `bccc5d06` | `feat(pomodoro): 支持1-99分钟自定义专注时长` | 番茄钟自定义时长、统计联动、文档 |
| 21 | `74d6ba9e` | `fix(audit): 修复全功能审计发现的问题` | 404/403 错误页、操作日志、在线人数、课程模板、账号校验、提交状态 |
| 22 | `1e3cff26` | `feat(teacher): 支持教师修改自己发布的任务` | `updatePublished`、教师编辑页、权限与状态校验、文档 |

> 第 22 条为 1.3.2 教师编辑功能提交；第 23 条为本次 1.3.2 文档同步提交（本表、README、报告、AI 说明），其哈希以 `git log` 为准；`v1.3.2` 标签指向该次文档同步后的 HEAD。完整历史共 23 条。

查看完整历史：

```bash
git log --oneline --graph --decorate --all
git log --stat
git log --format="%h %an %ad %s" --date=short
```

按作者统计：

```bash
git shortlog -sne
```

---

## 5. 远程仓库（Gitee / GitHub）

### 5.1 创建远程仓库

在 Gitee 或 GitHub 新建空仓库，不要勾选自动生成 README。

### 5.2 关联并推送

```bash
git remote add origin https://gitee.com/<用户名>/study-task-javaweb.git
# 或
git remote add origin https://github.com/<用户名>/study-task-javaweb.git

git branch -M main
git push -u origin main
git push origin --tags
```

### 5.3 日常协作

```bash
git checkout develop
git pull --rebase origin develop
git checkout -b feature/task-comment
# 开发与提交
git add <files>
git commit -m "feat(task): 增加任务评论"
git push -u origin feature/task-comment
# 在平台上发起 Pull Request，审查后合并
```

### 5.4 冲突处理

```bash
git fetch origin
git rebase origin/develop
# 解决冲突后
git add <resolved-files>
git rebase --continue
```

原则：先拉后推；不强制推送 `main`；冲突解决后必须重新编译与自测。

---

## 6. 小组扩展方式

若按 3–4 人小组提交，建议按模块拆分，保证每人都有独立、可解释的提交：

| 成员 | 负责模块 | 建议分支 | 示例提交 |
| --- | --- | --- | --- |
| 成员 A | 数据库、实体、DAO | `feature/data-layer` | `feat(dao): 实现任务与审核数据访问` |
| 成员 B | 认证、权限、过滤器、监听器 | `feature/security` | `feat(security): 增加 RBAC 与 CSRF 过滤` |
| 成员 C | 任务、审核、统计业务 | `feature/task-review` | `feat(task): 实现审核状态机` |
| 成员 D | JSP、CSS、JS、文档 | `feature/ui-docs` | `feat(ui): 完成任务看板与统计页面` |

要求：

1. 每位成员配置自己的 `user.name` 与 `user.email`；
2. 每人至少独立完成一个有业务价值的提交，不使用“合并提交”代替个人贡献；
3. 提交信息写明模块与目的；
4. 合并前由另一名成员做代码审查（Pull Request 评论）；
5. 在报告中记录每人负责的模块与提交哈希。

配置示例：

```bash
git config user.name "成员姓名"
git config user.email "成员邮箱"
```

---

## 7. 版本标签

```bash
git tag -a v1.3.2 -m "1.3.2：教师可修改自己发布的任务"
git push origin v1.3.2
```

标签说明：

- `v1.1.x`：旧 Spring Boot 版本（已归档）；
- `v1.2.0`：JavaWeb 重构版，任务审核、RBAC、操作日志；
- `v1.3.0`：教师发布任务/公告、教师维护学生课表、学生课程表只读；
- `v1.3.1`：全功能审计修复（404/403 错误页、操作日志成功标记、在线人数口径、课程模板入口、账号字段校验、提交状态收紧）；
- `v1.3.2`：教师可修改自己发布且在 `TODO/DOING/PENDING/REJECTED` 状态的任务，接收学生与任务状态不变，已通过/已取消任务只读，当前交付版本。

---

## 8. 提交前检查清单

- [ ] `mvn -q -DskipTests package` 构建成功
- [ ] 数据库脚本可从空库执行
- [ ] 三种角色登录与核心流程自测通过
- [ ] 未提交 `target/`、`.idea/`、`video/`、密码与密钥
- [ ] 提交信息符合规范
- [ ] 文档中的账号、端口、路径与实际一致
