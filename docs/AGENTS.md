# 项目计划与进度管理系统 后端需求规格说明书（工程化终版）

**文档版本**：V2.0**更新日期**：2026-04-08**适配框架**：若依 (RuoYi) 单体 / 微服务版**适用范围**：后端代码开发、接口设计、数据库设计、单元测试、联调测试**文档原则**：100% 贴合甲方业务需求 + 严格遵循若依开发规范 + 无越权漏洞 + 可直接落地编码

---

## 1 文档基础信息

### 1.1 文档目的

定义项目计划与进度管理系统**后端全部业务需求、接口规则、权限体系、数据结构、流程规范**，作为后端开发、测试、联调的唯一依据，确保代码零侵入接入若依框架，功能合规、权限严谨、流程闭环。

### 1.2 业务范围

覆盖**项目管理、WBS 工作分解、三年滚动计划、任务进度填报、进度监控看板、计划变更审批、消息预警、系统配置、审计日志**全业务模块。

### 1.3 最高优先级声明

本文档所有开发规则，**必须严格遵循前置《若依 (RuoYi) 后端开发专属规范文档》** ，若依规范优先级高于本文档所有业务规则，出现冲突时必须以若依规范为准。

**执行要求**：基于本文档 100% 严格落地业务开发，同时保证代码可直接无缝接入公司统一若依大项目，零侵入、零改造、100% 接口与数据交互一致性。

**开发边界**：仅负责业务模块后端接口、业务逻辑及数据持久化开发，**禁止修改若依框架原生核心代码、禁止开发若依已原生提供的基础功能（登录、布局、路由守卫、权限体系等）** 。

### 1.4 全局红线禁令（AI 严禁违反，违反则生成代码直接作废）

1. ❌ 严禁修改若依框架任何核心文件，包括但不限于 `com.ruoyi.common.config` 配置类、`com.ruoyi.common.utils` 工具类、`com.ruoyi.framework.security` 安全相关包。
2. ❌ 严禁自定义 MyBatis 一级缓存，必须 100% 使用若依原生配置的缓存策略。
3. ❌ 严禁自定义权限校验逻辑，所有权限校验必须 100% 复用若依原生权限体系，包括注解、过滤器等。
4. ❌ 严禁自定义事务管理逻辑，必须遵循若依原生事务管理配置，禁止随意修改事务传播行为、隔离级别等。
5. ❌ 严禁硬编码数据库连接信息、配置参数等，必须从若依统一配置文件中读取。
6. ❌ 严禁开发若依已原生提供的接口，包括登录、登出、通用文件上传下载等接口，仅开发业务功能接口。
7. ❌ 严禁编写无注释的代码，关键业务逻辑、接口必须有清晰的中文注释，解释功能及参数含义。
8. ❌ 严禁私自引入若依大项目未预装的第三方依赖，特殊依赖必须提前与大项目负责人确认版本兼容性后方可使用。
9. ❌ 严禁自定义统一异常处理逻辑，必须复用若依原生异常处理机制，保证异常信息的统一格式与友好提示。
10. ❌ 严禁自定义用户认证逻辑，必须 100% 复用若依原生认证体系，禁止重复造轮子。
11. ❌ 严禁忽略审批阶段锁逻辑，禁止越权审批、驳回后无法重提等流程漏洞。
12. ❌ 严禁未按数据权限规则过滤数据，确保不同角色只能查看 / 操作对应权限范围内的数据。

---

## 2 项目基础上下文

### 2.1 技术栈规范（固定，完全复用若依内置能力）

- 基础技术栈：**100% 对齐若依大项目版本**，包含 Spring Boot + Spring Security + MyBatis-Plus + MySQL 8.0+ + Redis
- 工具类：100% 优先复用若依原生封装的工具类，如 `StringUtils`、`DateUtils`、`SecurityUtils` 等，禁止重复造轮子
- 日志框架：复用若依原生配置的 Logback，按照既定的日志级别和格式输出日志；所有增删改查接口必须添加若依原生 `@Log` 注解，记录操作日志
- 事务与异常：复用若依原生 `@Transactional` 事务注解、统一异常处理机制，增删改接口必须添加事务注解，异常抛出若依 `ServiceException`

### 2.2 代码强制要求

- Java 代码遵循阿里巴巴 Java 开发手册规范，无冗余代码、无潜在空指针等风险
- 方法、类、变量命名清晰，见名知意，符合驼峰命名法；接口、类、方法必须添加中文注释，关键业务逻辑需详细注释
- 业务逻辑分层清晰，分为 Controller 层、Service 层、Mapper 层，各层职责明确，低耦合；Controller 层仅负责接收请求、返回响应，业务逻辑全部放在 Service 层
- 所有功能严格遵循本文档定义，无需求外的冗余功能；接口必须绑定权限注解、数据权限注解（如需），无权限遗漏

### 2.3 目录与文件命名强制规范（完全对齐若依标准）

plaintext

```
ruoyi-project-manage/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── ruoyi/
│   │   │           └── projectmanage/
│   │   │               ├── controller/  // 业务接口层
│   │   │               │   ├── ProjectController.java  // 项目管理接口
│   │   │               │   ├── WbsController.java  // WBS模块接口
│   │   │               │   ├── TaskController.java  // 任务管理接口
│   │   │               │   ├── PlanController.java  // 滚动计划接口
│   │   │               │   ├── ChangeController.java  // 变更管理接口
│   │   │               │   ├── DashboardController.java  // 看板接口
│   │   │               │   └── SystemController.java  // 系统通用接口
│   │   │               ├── service/  // 业务逻辑层
│   │   │               │   ├── IProjectService.java
│   │   │               │   ├── IWbsService.java
│   │   │               │   ├── ITaskService.java
│   │   │               │   ├── IPlanService.java
│   │   │               │   ├── IChangeService.java
│   │   │               │   ├── IDashboardService.java
│   │   │               │   ├── ISystemService.java
│   │   │               │   └── impl/
│   │   │               │       ├── ProjectServiceImpl.java
│   │   │               │       ├── WbsServiceImpl.java
│   │   │               │       ├── TaskServiceImpl.java
│   │   │               │       ├── PlanServiceImpl.java
│   │   │               │       ├── ChangeServiceImpl.java
│   │   │               │       ├── DashboardServiceImpl.java
│   │   │               │       └── SystemServiceImpl.java
│   │   │               ├── mapper/  // 数据持久层
│   │   │               │   ├── ProjectMapper.java
│   │   │               │   ├── WbsMapper.java
│   │   │               │   ├── TaskMapper.java
│   │   │               │   ├── PlanMapper.java
│   │   │               │   ├── ChangeMapper.java
│   │   │               │   ├── DashboardMapper.java
│   │   │               │   └── SystemMapper.java
│   │   │               ├── domain/  // 实体类（与数据库表一一对应）
│   │   │               │   ├── Project.java
│   │   │               │   ├── WbsNode.java
│   │   │               │   ├── Task.java
│   │   │               │   ├── Plan.java
│   │   │               │   ├── ChangeApply.java
│   │   │               │   ├── DashboardData.java
│   │   │               │   ├── SystemConfig.java
│   │   │               │   ├── Message.java
│   │   │               │   ├── TaskProgressHistory.java
│   │   │               │   └── enums/  // 枚举类（统一管理状态、角色等）
│   │   │               │       ├── UserRoleEnum.java
│   │   │               │       ├── TaskStatusEnum.java
│   │   │               │       ├── ApprovalStageEnum.java
│   │   │               │       └── WarningLevelEnum.java
│   │   │               ├── utils/  // 业务工具类（仅封装业务相关，不重复若依工具）
│   │   │               │   ├── ProjectUtils.java
│   │   │               │   ├── WbsUtils.java
│   │   │               │   └── TaskUtils.java
│   │   ├── resources/
│   │   │   ├── mapper/  // MyBatis映射文件（与Mapper接口一一对应）
│   │   │   │   ├── ProjectMapper.xml
│   │   │   │   ├── WbsMapper.xml
│   │   │   │   ├── TaskMapper.xml
│   │   │   │   ├── PlanMapper.xml
│   │   │   │   ├── ChangeMapper.xml
│   │   │   │   ├── DashboardMapper.xml
│   │   │   │   └── SystemMapper.xml
│   │   │   ├── application-dev.yml  // 开发环境配置（复用若依格式，不硬编码）
│   │   │   └── application-prod.yml  // 生产环境配置（复用若依格式，不硬编码）
│   └── test/
│       └── java/
│           └── com/
│               └── ruoyi/
│                   └── projectmanage/  // 单元测试目录（对应各层测试）
│                       ├── controller/
│                       ├── service/
│                       └── mapper/
└── pom.xml  // 项目依赖管理文件（仅引入若依已预装依赖，不新增未确认依赖）
```

---

## 3 全局权限控制规范（100% 复用若依原生体系）

### 3.1 权限标识全量规范（固定，与若依后台菜单 / 前端路由强绑定）

#### 3.1.1 命名规则

格式：`project_manage:[业务模块]:[操作]`，**操作枚举**：`list`（查询）、`add`（新增）、`edit`（编辑）、`remove`（删除）、`save`（保存 / 新增 / 编辑）、`publish`（发布）、`approve`（审批）、`import`（导入）、`export`（导出）、`config`（配置）、`message`（消息）、`log`（日志）。

#### 3.1.2 全量权限标识对照表（覆盖所有业务模块）

表格

| 业务模块       | 权限标识 | 对应操作                                       | 适用角色范围                                                           |
| ---------------- | ---------- | ------------------------------------------------ | ------------------------------------------------------------------------ |
| 项目基础管理   | `project_manage:project:list`         | 项目列表查询、详情查看                         | 全部角色                                                               |
| 项目基础管理   | `project_manage:project:add`         | 新增项目                                       | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 项目基础管理   | `project_manage:project:edit`         | 编辑项目（仅未发布滚动计划的项目）             | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 项目基础管理   | `project_manage:project:remove`         | 逻辑删除项目（级联删除关联数据）               | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| WBS 可视化管理 | `project_manage:wbs:tree`         | 查询 WBS 树形结构                              | 全部角色                                                               |
| WBS 可视化管理 | `project_manage:wbs:save`         | 新增 / 编辑 WBS 节点（含批量导入）             | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| WBS 可视化管理 | `project_manage:wbs:delete`         | 删除 WBS 节点（仅无子节点 / 无关联任务的节点） | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| WBS 可视化管理 | `project_manage:wbs:import`         | 批量导入 WBS 节点（Excel 解析）                | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| WBS 可视化管理 | `project_manage:wbs:export`         | 导出 WBS 节点为 Excel/PDF                      | 全部角色                                                               |
| 任务管理       | `project_manage:task:list`         | 任务列表查询、详情查看                         | 全部角色                                                               |
| 任务管理       | `project_manage:task:update`         | 更新任务进度、实际时间、状态                   | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER、OPERATOR（仅自身任务） |
| 任务管理       | `project_manage:task:pause`         | 暂停 / 恢复任务                                | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 任务管理       | `project_manage:task:remove`         | 逻辑删除任务（仅未完成 / 无变更记录的任务）    | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 三年滚动计划   | `project_manage:plan:save`         | 保存滚动计划（草稿）                           | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 三年滚动计划   | `project_manage:plan:publish`         | 发布滚动计划（触发审批流程）                   | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 三年滚动计划   | `project_manage:plan:milestone`         | 关联里程碑                                     | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 三年滚动计划   | `project_manage:plan:version`         | 查看历史版本、版本对比                         | 全部角色                                                               |
| 三年滚动计划   | `project_manage:plan:version:remove`         | 删除历史版本（仅草稿 / 驳回版本）              | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 变更管理       | `project_manage:change:apply`         | 发起变更申请（草稿 / 提交）                    | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER、OPERATOR（仅自身任务） |
| 变更管理       | `project_manage:change:approve`         | 审批变更申请（型号办 / 科研处终审）            | MODEL\_DIRECTOR、RESEARCH\_AUDITOR                               |
| 变更管理       | `project_manage:change:list`         | 查询变更记录、导出变更报告                     | 全部角色                                                               |
| 变更管理       | `project_manage:change:remove`         | 删除变更申请（仅草稿 / 驳回状态）              | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER、OPERATOR（仅自身申请） |
| 进度监控看板   | `project_manage:dashboard:core`         | 查询核心指标（整体进度、任务统计）             | 全部角色                                                               |
| 进度监控看板   | `project_manage:dashboard:chart`         | 查询图表数据（甘特图 / 饼图 / 柱状图）         | 全部角色                                                               |
| 进度监控看板   | `project_manage:dashboard:warning`         | 处理预警任务、查看预警记录                     | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 进度监控看板   | `project_manage:dashboard:deviation`         | 执行偏差分析、生成分析报告                     | ADMIN、MODEL\_DIRECTOR、PROJECT\_MANAGER                         |
| 系统通用模块   | `project_manage:system:message`         | 消息查询、标记已读、删除                       | 全部角色                                                               |
| 系统通用模块   | `project_manage:system:config`         | 预警规则、模板管理配置（仅 ADMIN）             | ADMIN                                                                  |
| 系统通用模块   | `project_manage:system:log`         | 审计日志查询、导出                             | ADMIN、MODEL\_DIRECTOR                                              |

### 3.2 角色权限映射（固定，与若依后台角色配置及前端一致）

#### 3.2.1 完整角色枚举类（含业务注释与权限范围）

java

运行

```
/**
 * 全局用户角色枚举（与若依后台角色编码一一映射）
 * 业务场景：科研项目计划与进度管理系统
 */
public enum UserRoleEnum {
    /**
     * 科研综合处管理员（ADMIN）
     * 权限范围：系统全功能操作、角色权限分配、系统配置、审计日志管理
     * 数据范围：查看/操作所有项目、任务、WBS、滚动计划、变更申请数据
     */
    ADMIN("admin"),

    /**
     * 型号办主任（MODEL_DIRECTOR）
     * 权限范围：项目审批、变更一级审批、预警处理、项目总体把控
     * 数据范围：查看所有项目数据，仅可操作审批、预警相关功能
     */
    MODEL_DIRECTOR("model_director"),

    /**
     * 项目办/总师（PROJECT_MANAGER）
     * 权限范围：WBS分解、滚动计划编制、任务分配、项目进度监控、变更初审
     * 数据范围：仅查看/操作自己负责的项目及下属WBS、任务、滚动计划数据
     */
    PROJECT_MANAGER("project_manager"),

    /**
     * 执行单位经办人（OPERATOR）
     * 权限范围：任务进度填报、自身任务变更申请、查看授权项目数据
     * 数据范围：仅查看自己参与的项目、自己负责的任务数据，无审批/配置权限
     */
    OPERATOR("operator"),

    /**
     * 科研综合处审批人（RESEARCH_AUDITOR）
     * 权限范围：变更申请终审、查看所有项目数据、预警处理
     * 数据范围：查看所有项目数据，仅可操作变更审批相关功能
     */
    RESEARCH_AUDITOR("research_auditor"),

    /**
     * 科研综合处抄送人员（RESEARCH_CC）
     * 权限范围：仅查看变更申请、项目进度等数据，无任何操作权限
     * 数据范围：查看所有项目数据，仅接收消息通知
     */
    RESEARCH_CC("research_cc"),

    /**
     * 只读查看用户（VIEWER）
     * 权限范围：仅查看授权项目、任务、WBS等数据，无任何操作权限
     * 数据范围：仅查看管理员/项目负责人授权的项目及任务数据
     */
    VIEWER("viewer");

    private final String role;

    UserRoleEnum(String role) {
        this.role = role;
    }

    public String getRole() {
        return role;
    }
}
```

### 3.3 权限校验实现规范（强制落地）

#### 3.3.1 接口层权限校验（核心入口）

所有业务接口**必须**在 Controller 方法上添加**若依原生权限注解**，禁止自定义权限拦截逻辑：

- **接口权限校验**：使用 `@PreAuthorize("@ss.hasPermi('权限标识')")`，示例：
  java

  运行

  ```
  // 项目列表接口（全部角色可见）
  @GetMapping("/list")
  @PreAuthorize("@ss.hasPermi('project_manage:project:list')")
  public TableDataInfo list(Project project) {
      startPage();
      List<Project> list = projectService.selectProjectList(project);
      return getDataTable(list);
  }
  ```
- **审批流程权限锁**：结合`ApprovalStageEnum`（审批阶段），在接口层增加**角色 + 阶段**双重校验，示例：
  java

  运行

  ```
  // 审批变更申请接口（仅型号办/科研处终审角色可操作）
  @PostMapping("/approve")
  @PreAuthorize("@ss.hasPermi('project_manage:change:approve')")
  public AjaxResult approve(@RequestBody ChangeApproveDTO dto) {
      // 二次校验：审批阶段与角色匹配
      ChangeApply change = changeService.selectChangeApplyById(dto.getApplyId());
      if (change.getApprovalStage() == ApprovalStageEnum.MODEL_APPROVE.getCode() 
          && !SecurityUtils.hasRole(UserRoleEnum.MODEL_DIRECTOR.getRole())) {
          throw new ServiceException("仅型号办主任可审批该阶段变更申请");
      }
      if (change.getApprovalStage() == ApprovalStageEnum.RESEARCH_APPROVE.getCode() 
          && !SecurityUtils.hasRole(UserRoleEnum.RESEARCH_AUDITOR.getRole())) {
          throw new ServiceException("仅科研综合处审批人可终审该变更申请");
      }
      return AjaxResult.success(changeService.approveChange(dto));
  }
  ```

#### 3.3.2 数据层权限校验（核心兜底）

所有列表查询接口**必须**添加**若依原生** **`@DataScope`****注解**，实现**数据行级过滤**，确保用户只能查看有权限的数据，禁止手动编写 SQL 过滤条件（特殊场景除外）：

- **数据权限注解规范**：格式为`@DataScope(deptAlias = "表别名", userAlias = "用户ID别名")`，结合角色动态生成过滤 SQL，示例：
  java

  运行

  ```
  // 任务列表接口（数据权限过滤）
  @GetMapping("/list")
  @PreAuthorize("@ss.hasPermi('project_manage:task:list')")
  @DataScope(deptAlias = "t", userAlias = "leader_id") // 按部门/负责人过滤
  public TableDataInfo list(Task task) {
      startPage();
      List<Task> list = taskService.selectTaskList(task);
      return getDataTable(list);
  }
  ```
- **数据权限过滤规则**（与`UserRoleEnum`强绑定，由若依框架自动生成 SQL）：
  表格

  | 角色                 | 数据过滤规则                                              |
  | ---------------------- | ----------------------------------------------------------- |
  | ADMIN                | 无过滤，查看所有项目、任务、WBS 等数据                    |
  | MODEL\_DIRECTOR   | 查看所有数据，仅可操作审批、预警处理相关数据              |
  | PROJECT\_MANAGER  | 仅查看 / 操作**自己负责**的项目及下属 WBS、任务、滚动计划             |
  | OPERATOR             | 仅查看**自己参与**的项目、**自己负责**的任务，仅可操作自身任务进度 / 变更申请     |
  | RESEARCH\_AUDITOR | 查看所有数据，仅可操作变更终审相关功能                    |
  | RESEARCH\_CC      | 查看所有数据，无任何操作权限（仅查看）                    |
  | VIEWER               | 仅查看管理员 / 项目负责人**授权**的项目及任务数据，无任何操作权限 |

#### 3.3.3 权限校验流程闭环

1. **接口层**：通过`@PreAuthorize`校验**接口操作权限**，无权限则直接返回 403；
2. **服务层**：通过`SecurityUtils`工具类校验**角色权限**，结合业务逻辑补充特殊权限校验（如审批阶段、数据归属）；
3. **数据层**：通过`@DataScope`自动生成**数据过滤 SQL**，确保数据行级权限；
4. **日志层**：所有权限校验失败 / 成功操作，均通过若依原生日志框架记录，便于审计排查。

---

## 4 全局数据类型与结构定义（与前端及若依字典配置对齐）

### 4.1 数据类型定义

- 复用前端定义的枚举类型，与后端枚举类（`UserRoleEnum`、`TaskStatusEnum`等）完全一致，确保前后端数据一致性；禁止后端自定义与前端不一致的枚举值
- 数据库表字段类型与实体类属性类型严格对应：数据库 `datetime` 对应 Java `LocalDateTime`，`date` 对应 `LocalDate`，`int/tinyint` 对应 `Integer`，主键统一使用 `bigint`（雪花算法 / 自增，对齐若依规范）
- 实体类必须继承若依原生 `BaseEntity`，复用创建时间、修改时间、创建人、修改人等公共字段；逻辑删除复用若依 `del_flag` 字段，禁止自定义逻辑删除字段

### 4.2 全局枚举定义（与前端字典强绑定）

java

运行

```
/**
 * 任务状态枚举
 */
public enum TaskStatusEnum {
    NOT_STARTED(0, "未开始"),
    IN_PROGRESS(1, "进行中"),
    COMPLETED(2, "已完成"),
    DELAYED(3, "延期"),
    PAUSED(4, "暂停");

    private final Integer code;
    private final String name;
    // 构造方法、getter省略
}

/**
 * 审批阶段枚举
 */
public enum ApprovalStageEnum {
    DRAFT(0, "草稿"),
    MODEL_APPROVE(1, "待型号办审批"),
    RESEARCH_APPROVE(2, "待科研处终审"),
    APPROVED(3, "审批通过"),
    REJECTED(4, "审批驳回");

    private final Integer code;
    private final String name;
    // 构造方法、getter省略
}

/**
 * 预警级别枚举
 */
public enum WarningLevelEnum {
    NORMAL(0, "正常"),
    RISK(1, "风险预警"),
    DELAY(2, "延期预警");

    private final Integer code;
    private final String name;
    // 构造方法、getter省略
}
```

### 4.3 数据库表结构设计（与实体类一一对应）

所有表名前缀为 `t_`，符合若依规范；字段名使用下划线命名法，实体类属性使用驼峰命名法，MyBatis 映射文件中做好字段映射，禁止字段名不一致。

#### 4.3.1 核心业务表

表格

| 表名 | 表说明         | 核心字段（含类型、约束）                                                                                                                                                                                                                                                                                                                                                                                | 索引建议                                                                                   |
| ------ | ---------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------- | -------------------------------------------------------------------------------------------- |
| `t_project`     | 项目表         | id (bigint, PK)、project\_name (varchar, 非空)、project\_code (varchar, 唯一)、leader\_id (bigint)、start\_time (datetime)、end\_time (datetime)、project\_members (json)、status (tinyint)、del\_flag (tinyint)                                                                                                                                                                   | idx\_project\_code、idx\_leader\_id                                            |
| `t_wbs_node`     | WBS 节点表     | id (bigint, PK)、project\_id (bigint)、wbs\_code (varchar, 唯一)、node\_name (varchar, 非空)、parent\_id (bigint, 顶级为 0)、plan\_start\_time (datetime)、plan\_end\_time (datetime)、leader\_id (bigint)、del\_flag (tinyint)                                                                                                                                           | idx\_project\_id、idx\_parent\_id、idx\_wbs\_code                        |
| `t_task`     | 任务表         | id (bigint, PK)、project\_id (bigint)、wbs\_node\_id (bigint)、task\_name (varchar, 非空)、plan\_start\_time (datetime)、plan\_end\_time (datetime)、actual\_start\_time (datetime)、actual\_end\_time (datetime)、progress (int, 0-100)、status (tinyint)、leader\_id (bigint)、progress\_desc (text)、del\_flag (tinyint)                                | idx\_project\_id、idx\_wbs\_node\_id、idx\_leader\_id、idx\_status |
| `t_rolling_plan`     | 滚动计划表     | id (bigint, PK)、project\_id (bigint)、milestone\_id (bigint)、year (int)、event\_name (varchar, 非空)、plan\_complete\_time (datetime)、leader\_id (bigint)、version (varchar)、status (tinyint)、del\_flag (tinyint)                                                                                                                                                             | idx\_project\_id、idx\_version                                                    |
| `t_change_apply`     | 变更申请表     | id (bigint, PK)、project\_id (bigint)、task\_id (bigint, 可选)、change\_type (tinyint)、change\_reason (text, 非空)、before\_change (json)、after\_change (json)、influence\_scope (varchar)、influence\_desc (text)、approval\_stage (tinyint)、approver\_id (bigint)、approval\_opinion (text)、reject\_reason (text)、cc\_id (bigint)、del\_flag (tinyint) | idx\_project\_id、idx\_task\_id、idx\_approval\_stage                    |
| `t_system_config`     | 系统配置表     | id (bigint, PK)、config\_key (varchar, 唯一)、config\_value (text)、config\_desc (varchar)、del\_flag (tinyint)                                                                                                                                                                                                                                                                             | idx\_config\_key                                                                     |
| `t_message`     | 消息表         | id (bigint, PK)、user\_id (bigint)、message\_type (tinyint)、message\_content (text)、is\_read (tinyint, 0 - 未读)、related\_id (bigint)、create\_time (datetime)、del\_flag (tinyint)                                                                                                                                                                                             | idx\_user\_id、idx\_is\_read                                                   |
| `t_task_progress_history`     | 任务进度历史表 | id(bigint, PK)、task\_id(bigint)、progress(int)、progress\_desc(text)、update\_time(datetime)、update\_by(bigint)                                                                                                                                                                                                                                                                           | idx\_task\_id、idx\_update\_time                                               |

---

## 5 接口开发规范与业务逻辑

所有接口必须严格遵循以下定义，接口路径、请求方式、参数、响应数据、业务逻辑无偏差；响应数据统一使用若依原生 `AjaxResult`（单个结果）、`TableDataInfo`（分页结果），禁止自定义响应格式。

### 5.1 项目基础管理模块

#### 5.1.1 项目列表接口

- **接口路径**：`/api/project/list`
- **请求方式**：GET
- **请求参数**：projectName（模糊查询）、projectCode（模糊查询）、leaderId、status、pageNum、pageSize
- **响应数据**：`TableDataInfo`（list: Project 列表，total: 总条数）
- **业务逻辑**：

  1. 权限校验：`@PreAuthorize("@ss.hasPermi('project_manage:project:list')")`
  2. 数据过滤：`@DataScope(deptAlias = "p", userAlias = "leader_id")`
  3. 按查询条件分页查询，返回有权限的项目列表
  4. 记录操作日志：`@Log(title = "项目管理", businessType = BusinessType.SELECT)`

#### 5.1.2 新增项目接口

- **接口路径**：`/api/project/create`
- **请求方式**：POST
- **请求参数**：Project 实体（不含 id、公共字段）
- **响应数据**：`AjaxResult<Project>`
- **业务逻辑**：

  1. 权限校验：`@PreAuthorize("@ss.hasPermi('project_manage:project:add')")`
  2. 校验项目编号唯一性（重复则抛出`ServiceException`）
  3. 校验起止时间合理性（endTime ≥ startTime）
  4. 保存项目信息到数据库
  5. 记录操作日志：`@Log(title = "项目管理", businessType = BusinessType.INSERT)`
  6. 事务注解：`@Transactional(rollbackFor = Exception.class)`

#### 5.1.3 编辑项目接口

- **接口路径**：`/api/project/update`
- **请求方式**：PUT
- **请求参数**：Project 实体（含 id，必填）
- **响应数据**：`AjaxResult<Boolean>`
- **业务逻辑**：

  1. 权限校验：`@PreAuthorize("@ss.hasPermi('project_manage:project:edit')")`
  2. 校验项目是否存在
  3. 校验项目编号唯一性（排除自身）
  4. 校验起止时间合理性
  5. 更新项目信息到数据库
  6. 记录操作日志：`@Log(title = "项目管理", businessType = BusinessType.UPDATE)`
  7. 事务注解：`@Transactional(rollbackFor = Exception.class)`

#### 5.1.4 删除项目接口

- **接口路径**：`/api/project/{id}`
- **请求方式**：DELETE
- **请求参数**：id（路径参数，必填）
- **响应数据**：`AjaxResult<Boolean>`
- **业务逻辑**：

  1. 权限校验：`@PreAuthorize("@ss.hasPermi('project_manage:project:remove')")`
  2. 校验项目是否存在
  3. 级联删除关联数据（WBS 节点、任务、滚动计划、变更申请）
  4. 逻辑删除项目（更新 del\_flag 为 1）
  5. 记录操作日志：`@Log(title = "项目管理", businessType = BusinessType.DELETE)`
  6. 事务注解：`@Transactional(rollbackFor = Exception.class)`