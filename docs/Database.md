# 项目管理数据库概览

本文档基于当前脚本 [script/sql/ry_project_manage.sql](script/sql/ry_project_manage.sql) 自动整理，帮助你从整体到细节理解数据库结构、表关系与业务数据流。

## 1. 数据库整体结构（总览图）

```mermaid
flowchart LR
		A[t_project\n项目主表]
		B[t_wbs_node\nWBS节点]
		C[t_task\n任务]
		D[t_task_progress_history\n任务进度历史]
		E[t_rolling_plan\n滚动计划]
		F[t_change_apply\n变更申请]
		G[t_message\n消息通知]
		H[t_system_config\n系统配置]

		A --> B
		A --> C
		A --> E
		A --> F
		B --> C
		C --> D
		C --> F
		F --> G
		C --> G
		H -. 配置驱动 .-> E
		H -. 配置驱动 .-> F
```

## 2. 表关系图（ER逻辑）

说明：当前脚本主要通过业务字段建立关联（如 `project_id`、`task_id`），未显式定义外键约束；下图为逻辑外键关系。

```mermaid
erDiagram
		t_project ||--o{ t_wbs_node : project_id
		t_project ||--o{ t_task : project_id
		t_project ||--o{ t_rolling_plan : project_id
		t_project ||--o{ t_change_apply : project_id

		t_wbs_node ||--o{ t_task : wbs_node_id
		t_task ||--o{ t_task_progress_history : task_id
		t_task ||--o{ t_change_apply : task_id

		t_task ||--o{ t_message : related_id
		t_change_apply ||--o{ t_message : related_id

		t_project {
			bigint id PK
			varchar project_name
			varchar project_code UK
			bigint leader_id
			datetime start_time
			datetime end_time
			tinyint status
			tinyint del_flag
			varchar tenant_id
		}

		t_wbs_node {
			bigint id PK
			bigint project_id
			varchar wbs_code UK
			varchar node_name
			bigint parent_id
			tinyint node_type
			tinyint del_flag
			varchar tenant_id
		}

		t_task {
			bigint id PK
			bigint project_id
			bigint wbs_node_id
			varchar task_name
			int progress
			tinyint status
			bigint leader_id
			tinyint del_flag
			varchar tenant_id
		}

		t_task_progress_history {
			bigint id PK
			bigint task_id
			int progress
			text progress_desc
			datetime update_time
			tinyint del_flag
			varchar tenant_id
		}

		t_rolling_plan {
			bigint id PK
			bigint project_id
			bigint milestone_id
			int year
			varchar event_name
			datetime plan_complete_time
			varchar version
			tinyint status
			tinyint del_flag
			varchar tenant_id
		}

		t_change_apply {
			bigint id PK
			bigint project_id
			bigint task_id
			tinyint change_type
			tinyint approval_stage
			bigint approver_id
			text approval_opinion
			tinyint del_flag
			varchar tenant_id
		}

		t_message {
			bigint id PK
			bigint user_id
			tinyint message_type
			bigint related_id
			tinyint is_read
			tinyint del_flag
			varchar tenant_id
		}

		t_system_config {
			bigint id PK
			varchar config_key UK
			text config_value
			varchar config_desc
			tinyint del_flag
			varchar tenant_id
		}
```

## 3. 分层理解（你可以这样记）

### 3.1 核心主数据层

- `t_project`：项目主档，所有业务的根。
- `t_wbs_node`：项目分解结构（WBS），支撑任务树。
- `t_task`：执行对象，承载进度与状态。

### 3.2 计划与执行层

- `t_rolling_plan`：里程碑/滚动计划，偏“计划侧”。
- `t_task_progress_history`：任务进度快照，偏“执行侧时间线”。

### 3.3 变更与协同层

- `t_change_apply`：变更申请与审批过程。
- `t_message`：消息通知（变更/任务触发提醒）。

### 3.4 配置层

- `t_system_config`：参数配置，控制提醒阈值、审批策略等规则。

## 4. 关键数据逻辑（业务流）

```mermaid
sequenceDiagram
		participant U as 用户
		participant P as t_project
		participant W as t_wbs_node
		participant T as t_task
		participant H as t_task_progress_history
		participant C as t_change_apply
		participant M as t_message

		U->>P: 创建项目
		U->>W: 分解WBS
		U->>T: 下发任务
		U->>T: 更新进度/状态
		T->>H: 写入进度历史
		U->>C: 发起变更申请
		C->>M: 审批通知消息
		U->>M: 已读/处理消息
```

## 5. 每张表在系统中的职责

| 表名 | 角色定位 | 主要关联 | 典型读写场景 |
|---|---|---|---|
| `t_project` | 项目主表 | 被 `t_wbs_node`/`t_task`/`t_rolling_plan`/`t_change_apply` 引用 | 项目列表、项目详情、状态统计 |
| `t_wbs_node` | 任务分解结构 | 归属 `t_project`，被 `t_task` 引用 | WBS树展示、节点负责人维护 |
| `t_task` | 执行任务中心 | 归属 `t_project` 与 `t_wbs_node` | 任务看板、进度更新、延期预警 |
| `t_task_progress_history` | 进度审计轨迹 | 归属 `t_task` | 进度时间线、复盘追溯 |
| `t_rolling_plan` | 中长期计划 | 归属 `t_project` | 年度/版本计划、里程碑追踪 |
| `t_change_apply` | 变更审批中心 | 归属 `t_project`，可关联 `t_task` | 范围/时间变更申请与审批 |
| `t_message` | 消息通知 | 与任务/变更事件关联 | 待办提醒、已读状态 |
| `t_system_config` | 配置中心 | 全局或租户级配置 | 阈值、策略、开关类配置 |

## 6. 统一字段规则（跨表）

大部分业务表采用统一治理字段，含义如下：

- `tenant_id`：租户隔离。
- `create_dept`：创建部门。
- `create_by/create_time`：创建审计。
- `update_by/update_time`：更新审计。
- `del_flag`：逻辑删除标记（0=有效，1=删除）。

这意味着系统默认遵循“多租户 + 逻辑删除 + 审计追踪”的设计。

## 7. 你可以重点关注的查询路径

### 7.1 项目总览

- `t_project` 主查。
- 左关联任务统计：`t_task`（按状态、进度聚合）。
- 可补充计划维度：`t_rolling_plan`。

### 7.2 任务详情

- 任务主信息：`t_task`。
- WBS位置信息：`t_wbs_node`。
- 历史进度：`t_task_progress_history`（按 `update_time` 倒序）。

### 7.3 变更闭环

- 变更申请：`t_change_apply`。
- 审批消息：`t_message`（按 `related_id` 或业务侧路由策略匹配）。

## 8. 后续优化建议（可选）

- 建议为 `project_id + del_flag`、`task_id + del_flag` 等高频条件增加联合索引。
- 若需要强一致约束，可逐步补充外键（当前更偏向互联网应用常见的“逻辑约束”模式）。
- `t_message.related_id` 当前为通用关联字段，建议配合 `message_type` 明确业务对象类型，避免歧义。

