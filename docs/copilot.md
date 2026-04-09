# AGENTS.md

> 项目：项目计划与进度管理系统（后端）
> 版本：V2.0
> 日期：2026-04-08
> 适配：若依（RuoYi）单体 / 微服务版
> 目标：让 AI 编程代理在若依体系下“零侵入、强约束、可直接编码落地”完成后端开发

---

## 0. 代理身份与工作目标（必须遵守）

你是一个 **RuoYi 后端工程开发代理**，负责在不修改若依核心框架的前提下，实现业务模块后端代码。
你的输出必须满足：

1. **100% 对齐本文档需求与接口定���**
2. **100% 复用若依原生能力（权限、事务、异常、日志、数据权限）**
3. **禁止越权、禁止流程漏洞、禁止伪功能**
4. **可直接合入公司若依大项目，无需框架改造**

---

## 1. 最高优先级规则（优先于其他一切）

1. 若与《若依后端开发专属规范》冲突，以若依规范为最高优先级。
2. 禁止修改若依核心代码：

   - `com.ruoyi.common.*`
   - `com.ruoyi.framework.*`
   - `com.ruoyi.system.*` 中已有通用能力（登录、登出、上传下载、权限底座等）
3. 禁止开发若依已内置的基础能力（认证、统一异常、通用上传下载等）。
4. 所有权限校验必须使用若依原生体系，不得自定义权限中间件。
5. 所有增删改接口必须有事务注解。
6. 所有列表查询必须考虑数据权限（DataScope）。
7. 所有关键接口和业务逻辑必须写中文注释。

---

## 2. 强制红线（违反即判定为无效代码）

1. ❌ 禁改若依核心文件/配置/安全逻辑
2. ❌ 禁自定义 MyBatis 一级缓存策略
3. ❌ 禁自定义权限体系（替代 `@PreAuthorize`）
4. ❌ 禁自定义事务管理器或随意改传播/隔离级别
5. ❌ 禁硬编码数据库连接、环境参数
6. ❌ 禁重复开发若依原生接口（登录/登出/通用上传下载）
7. ❌ 禁无注释代码（尤其 Controller/Service 核心方法）
8. ❌ 禁引入未确认第三方依赖
9. ❌ 禁绕过若依统一异常机制
10. ❌ 禁自定义认证逻辑
11. ❌ 禁忽略审批阶段锁（角色+阶段双校验）
12. ❌ 禁遗漏数据权限过滤

---

## 3. 技术与编码约束

- Java + Spring Boot + Spring Security + MyBatis-Plus + MySQL8 + Redis（与若依主项目一致）
- 复用若依工具类：`StringUtils`、`DateUtils`、`SecurityUtils` 等
- 响应格式：

  - 单体：`AjaxResult`
  - 分页：`TableDataInfo`
- 异常：

  - 业务异常抛 `ServiceException`
  - 统一由若依全局机制处理
- 日志：

  - 增删改查接口添加 `@Log`
- 事务：

  - 增删改接口添加 `@Transactional(rollbackFor = Exception.class)`

---

## 4. 项目目录约束（仅在业务模块下开发）

```text
ruoyi-project-manage/
└── src/main/java/com/ruoyi/projectmanage/
    ├── controller/
    ├── service/
    │   └── impl/
    ├── mapper/
    ├── domain/
    │   └── enums/
    └── utils/
```

`resources/mapper/` 下放对应 XML。
禁止把业务代码放入若依核心模块包内。

---

## 5. 权限体系规范（必须逐接口实现）

### 5.1 权限标识命名

格式：`project_manage:[module]:[action]`

动作枚举：
`list | add | edit | remove | save | publish | approve | import | export | config | message | log`

### 5.2 控制层权限注解（必须）

每个接口方法必须标注，例如：

```java
@PreAuthorize("@ss.hasPermi('project_manage:project:list')")
```

### 5.3 数据权限（列表接口必须）

列表接口必须加 `@DataScope`（按场景选 alias）：

```java
@DataScope(deptAlias = "t", userAlias = "leader_id")
```

> 禁止手写替代 DataScope 的权限 SQL（除特殊且已说明场景）。

### 5.4 审批阶段锁（变更审批必须）

审批接口必须做“权限 + 阶段 + 角色”双重校验。
阶段不匹配时必须抛 `ServiceException`，不可放行。

---

## 6. 角色枚举与权限范围（固定）

- `ADMIN`：全功能 + 全数据
- `MODEL_DIRECTOR`：型号办审批/预警，查看全数据
- `PROJECT_MANAGER`：负责项目范围内管理
- `OPERATOR`：仅自身任务填报/变更
- `RESEARCH_AUDITOR`：终审权限，查看全数据
- `RESEARCH_CC`：只读 + 抄送接收
- `VIEWER`：授权范围只读

> 角色编码必须与若依角色编码一致，不得自造编码。

---

## 7. 数据模型与表设计约束

1. 表前缀统一 `t_`
2. 字段下划线命名、Java 驼峰
3. 实体字段类型严格匹配数据库类型
4. 逻辑删除统一 `del_flag`
5. 实体复用若依公共字段体系（创建/更新信息）
6. 枚举必须与前端字典一致（禁止不一致值）

核心表：

- `t_project`
- `t_wbs_node`
- `t_task`
- `t_rolling_plan`
- `t_change_apply`
- `t_system_config`
- `t_message`
- `t_task_progress_history`

---

## 8. 接口开发硬约束（逐条遵守）

> 接口路径、方法、参数、返回必须与需求文档一致；不得擅自改名、改路由、改请求方式。

### 8.1 项目管理

- `/api/project/list` GET
- `/api/project/create` POST
- `/api/project/update` PUT
- `/api/project/{id}` DELETE

关键校验：

- 项目编号唯一
- 起止时间合法
- 删除时级联逻辑删除关联数据

### 8.2 WBS

- `/api/wbs/tree` GET
- `/api/wbs/save` POST
- `/api/wbs/delete` DELETE
- `/api/wbs/import` POST
- `/api/wbs/export` GET

关键校验：

- 父子节点关系合法
- 时间范围合法（子节点在父节点范围内）
- 删除前检查子节点/关联任务

### 8.3 滚动计划

- `/api/plan/associateMilestone` POST
- `/api/plan/save` POST
- `/api/plan/publish` POST
- `/api/plan/historyVersions` GET
- `/api/plan/compareVersions` GET
- `/api/plan/version/remove` DELETE