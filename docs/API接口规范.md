# API接口规范

**文档版本**：V1.0  
**更新日期**：2026-04-08  
**对齐依据**：`docs/AGENTS.md`（若依开发规范、权限/数据权限红线、响应体约定）

---

## 1 文档目的

统一你们项目后端业务接口的路径、请求方式、参数命名、响应结构与关键校验/权限要求，保证前后端联调、测试与后续迭代有一致口径。

---

## 2 统一约定（强制）

### 2.1 基础路径与接口版本

1. 所有业务接口统一使用基础前缀：`/api`
2. 接口路径按模块组织，例如：`/api/project/...`、`/api/wbs/...`、`/api/plan/...`、`/api/task/...`

### 2.2 请求方式约定

1. 列表查询：`GET`
2. 新增：`POST`
3. 编辑：`PUT`
4. 删除：`DELETE`
5. 文件导入/导出：
   1. 导入：`POST` + `multipart/form-data`
   2. 导出：`GET` 返回二进制文件流

### 2.3 认证与请求头

1. 认证方式采用若依/框架原生登录态（后端通过安全框架校验 token/Session）
2. 通用请求头：
   - `Content-Type: application/json;charset=UTF-8`（除文件上传/下载外）

### 2.4 分页参数

1. `pageNum`：页码，从 1 开始
2. `pageSize`：每页记录数

列表接口的分页响应统一为 `TableDataInfo`（见 2.5）。

### 2.5 响应体格式（强制复用若依原生）

1. 单个结果响应：`AjaxResult<T>`
2. 分页响应：`TableDataInfo`

示例（分页）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "list": [
      {}
    ],
    "total": 100
  }
}
```

示例（单个结果/布尔）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": true
}
```

### 2.6 时间字段格式

1. 计划类字段（如 `planStartTime`、`planEndTime`、`expectedCompletionTime`）统一使用：`yyyy-MM-dd`
2. 如存在 `datetime` 字段，统一使用：`yyyy-MM-dd HH:mm:ss`（或前后端约定的 ISO-8601 字符串）

### 2.7 权限与数据权限（强制）

1. 接口层权限校验：Controller 方法必须添加 `@PreAuthorize("@ss.hasPermi('权限标识')")`
2. 列表查询类接口必须添加 `@DataScope(...)`（按数据归属规则实现行级过滤）
3. 业务审批/状态流转接口必须执行二次业务校验（例如审批阶段与角色匹配），禁止越权

---

## 3 模块接口规范

### 3.1 项目基础管理

#### 3.1.1 项目列表接口

- 接口路径：`GET /api/project/list`
- 请求参数（Query）：
  - `projectName`：模糊查询（可选）
  - `projectCode`：模糊查询（可选）
  - `leaderId`：负责人（可选）
  - `status`：项目状态（可选）
  - `pageNum`：页码（必填）
  - `pageSize`：每页记录数（必填）
- 响应数据：`TableDataInfo`
  - `data.list`：`Project` 列表
  - `data.total`：总条数
- 权限标识：`project_manage:project:list`
- 数据权限：`@DataScope`（按 `leader_id` 等归属规则实现）
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.SELECT)`

#### 3.1.2 新增项目接口

- 接口路径：`POST /api/project/create`
- 请求参数（Body，必填字段见下）：
```json
{
  "projectName": "string",
  "projectCode": "string",
  "leaderId": 1,
  "startTime": "yyyy-MM-dd",
  "endTime": "yyyy-MM-dd",
  "members": ["string"],
  "projectStatus": "string"
}
```
- 响应数据：`AjaxResult<Project>`
- 权限标识：`project_manage:project:add`
- 校验要点：
  - `projectCode` 唯一性校验（重复抛出 `ServiceException`）
  - `endTime >= startTime`
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.INSERT)`

#### 3.1.3 编辑项目接口

- 接口路径：`PUT /api/project/update`
- 请求参数（Body，必填字段见下）：
```json
{
  "id": 1,
  "projectName": "string",
  "projectCode": "string",
  "leaderId": 1,
  "startTime": "yyyy-MM-dd",
  "endTime": "yyyy-MM-dd",
  "members": ["string"],
  "projectStatus": "string"
}
```
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:project:edit`
- 校验要点：
  - 校验项目是否存在
  - `projectCode` 唯一性校验（排除自身）
  - `endTime >= startTime`
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.UPDATE)`

#### 3.1.4 删除项目接口

- 接口路径：`DELETE /api/project/{id}`
- 请求参数（Path）：`id`（必填）
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:project:remove`
- 业务约束：
  - 级联删除/逻辑删除关联数据（按实现）
  - 逻辑删除项目（`del_flag`）
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.DELETE)`

---

### 3.2 WBS 可视化管理

#### 3.2.1 获取 WBS 树接口

- 接口路径：`GET /api/wbs/tree`
- 请求参数（Query）：
  - `projectId`（必填）
- 响应数据：`AjaxResult<List<WbsNodeTree>>`
- 权限标识：`project_manage:wbs:tree`
- 数据权限：`@DataScope`（按项目/负责人数据归属实现）

#### 3.2.2 新增 / 编辑 WBS 节点接口

- 接口路径：`POST /api/wbs/save`
- 请求参数（Body）：
```json
{
  "nodeId": 0,
  "wbsCode": "string",
  "nodeName": "string",
  "nodeType": "string",
  "parentId": 0,
  "planStartTime": "yyyy-MM-dd",
  "planEndTime": "yyyy-MM-dd",
  "responsiblePerson": "string"
}
```
- 响应数据：`AjaxResult<WbsNode>`
- 权限标识：`project_manage:wbs:save`
- 校验要点：
  - `planStartTime <= planEndTime`
  - WBS 编码唯一性校验
  - 父子节点时间范围关系（按实现规则校验）

#### 3.2.3 删除 WBS 节点接口

- 接口路径：`DELETE /api/wbs/delete`
- 请求参数（Query）：
  - `nodeId`（必填）
  - `projectId`（必填，用于权限校验/数据归属）
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:wbs:delete`
- 业务约束：节点是否允许删除（无子节点/无关联任务等按实现规则）

#### 3.2.4 导入 WBS 接口

- 接口路径：`POST /api/wbs/import`
- 请求方式：`multipart/form-data`
- 请求字段：
  - `file`：Excel 文件（必填）
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:wbs:import`
- 业务逻辑：
  - 解析 Excel
  - 校验关键字段（编码/时间/父子关系等）
  - 出错时记录错误清单（如实现支持）

#### 3.2.5 导出 WBS 接口

- 接口路径：`GET /api/wbs/export`
- 请求参数（Query）：
  - `projectId`（必填）
- 响应数据：返回 Excel/PDF 二进制文件流
- 关键约定：通过 `Content-Disposition` 指定文件名
- 权限标识：`project_manage:wbs:export`

---

### 3.3 三年滚动计划

#### 3.3.1 关联里程碑接口

- 接口路径：`POST /api/plan/associateMilestone`
- 请求参数（Body）：
```json
{
  "projectId": 1,
  "milestoneIds": [1, 2, 3]
}
```
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:plan:milestone`

#### 3.3.2 保存滚动计划接口

- 接口路径：`POST /api/plan/save`
- 请求参数（Body）：
```json
{
  "planId": 0,
  "projectId": 1,
  "milestoneId": 1,
  "year": "2026",
  "keyEvent": "string",
  "expectedCompletionTime": "yyyy-MM-dd",
  "responsiblePerson": "string"
}
```
- 响应数据：`AjaxResult<RollingPlan>`
- 权限标识：`project_manage:plan:save`

#### 3.3.3 发布滚动计划接口

- 接口路径：`POST /api/plan/publish`
- 请求参数（Body）：
```json
{
  "planId": 1,
  "version": "v1.0"
}
```
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:plan:publish`
- 业务逻辑：
  - 更新计划状态为“已发布”
  - 触发审批流程（按实现）

#### 3.3.4 版本管理接口

历史版本查询：

- 接口路径：`GET /api/plan/historyVersions`
- 请求参数（Query）：
  - `projectId`（必填）
- 响应数据：`AjaxResult<List<PlanHistoryVersion>>`
- 权限标识：`project_manage:plan:version`

版本对比：

- 接口路径：`POST /api/plan/compareVersions`
- 请求参数（Body）：
```json
{
  "projectId": 1,
  "version1": "v1.0",
  "version2": "v2.0"
}
```
- 响应数据：`AjaxResult<{ "differences": "string" }>`
- 权限标识：`project_manage:plan:version`

---

### 3.4 进度执行与任务管理

#### 3.4.1 获取任务列表接口

- 接口路径：`GET /api/task/list`
- 请求参数（Query）：
  - `projectId`（可选）
  - `leader`（可选）
  - `department`（可选）
  - `taskStatus`（可选）
  - `startTime`（可选，`yyyy-MM-dd`）
  - `endTime`（可选，`yyyy-MM-dd`）
  - `pageNum`（必填）
  - `pageSize`（必填）
- 响应数据：`TableDataInfo`
  - `data.list`：`Task` 列表
  - `data.total`：总条数
- 权限标识：`project_manage:task:list`
- 数据权限：`@DataScope`（按任务负责人/项目归属实现行级过滤）

返回示例（分页）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "list": [
      {
        "taskId": 1,
        "projectId": 1,
        "wbsNodeId": 10,
        "taskName": "示例任务",
        "planStartTime": "2026-01-10",
        "planEndTime": "2026-02-10",
        "actualStartTime": "2026-01-12",
        "actualEndTime": "2026-02-08",
        "progress": 60,
        "status": "1",
        "leaderId": 1001,
        "progressDesc": "当前进度描述"
      }
    ],
    "total": 42
  }
}
```

---

## 4 附录：字段/枚举约定

1. `status`、`projectStatus`、`nodeType`、`taskStatus` 等枚举值必须与前端字典/下拉枚举保持一致（以若依/前端字典配置为准）
2. `id` 字段在数据库层为 `bigint`，接口层按前后端序列化后的数字/字符串一致性处理
3. 所有新增/编辑接口的必填字段必须在服务层完成非空校验与业务校验，禁止仅依赖前端

<!-- 以下内容为重复拼接的历史残留，请忽略（直到文件末尾均为注释）

**文档版本**：V1.0  
**更新日期**：2026-04-08  
**对齐依据**：`docs/AGENTS.md`（若依开发规范、权限/数据权限红线、响应体约定）

---

## 1 文档目的

统一你们项目后端业务接口的路径、请求方式、参数命名、响应结构与关键校验/权限要求，保证前后端联调、测试与后续迭代有一致口径。

---

## 2 统一约定（强制）

### 2.1 基础路径与接口版本

1. 所有业务接口统一使用基础前缀：`/api`
2. 接口路径按模块组织，例如：`/api/project/...`、`/api/wbs/...`、`/api/plan/...`、`/api/task/...`

### 2.2 请求方式约定

1. 列表查询：`GET`
2. 新增：`POST`
3. 编辑：`PUT`
4. 删除：`DELETE`
5. 文件导入/导出：
   - 导入：`POST` + `multipart/form-data`
   - 导出：`GET` 返回二进制文件流

### 2.3 认证与请求头

1. 认证方式采用若依/框架原生登录态（后端通过安全框架校验 token/Session）
2. 通用请求头：
   - `Content-Type: application/json;charset=UTF-8`（除文件上传/下载外）

### 2.4 分页参数

1. `pageNum`：页码，从 1 开始
2. `pageSize`：每页记录数

列表接口的分页响应统一为 `TableDataInfo`（见 2.5）。

### 2.5 响应体格式（强制复用若依原生）

1. 单个结果响应：`AjaxResult<T>`
2. 分页响应：`TableDataInfo`

示例（分页）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "list": [
      {}
    ],
    "total": 100
  }
}
```

示例（单个结果/布尔）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": true
}
```

### 2.6 时间字段格式

1. 计划类字段（如 `planStartTime`、`planEndTime`、`expectedCompletionTime`）统一使用：`yyyy-MM-dd`
2. 如存在 `datetime` 字段，统一使用：`yyyy-MM-dd HH:mm:ss`（或前后端约定的 ISO-8601 字符串）

### 2.7 权限与数据权限（强制）

1. 接口层权限校验：Controller 方法必须添加 `@PreAuthorize("@ss.hasPermi('权限标识')")`
2. 列表查询类接口必须添加 `@DataScope(...)`（按数据归属规则实现行级过滤）
3. 业务审批/状态流转接口必须执行二次业务校验（例如审批阶段与角色匹配），禁止越权

---

## 3 模块接口规范

### 3.1 项目基础管理

#### 3.1.1 项目列表接口

- 接口路径：`GET /api/project/list`
- 请求参数（Query）：
  - `projectName`：模糊查询（可选）
  - `projectCode`：模糊查询（可选）
  - `leaderId`：负责人（可选）
  - `status`：项目状态（可选）
  - `pageNum`：页码（必填）
  - `pageSize`：每页记录数（必填）
- 响应数据：`TableDataInfo`
  - `data.list`：`Project` 列表
  - `data.total`：总条数
- 权限标识：`project_manage:project:list`
- 数据权限：`@DataScope`（按 `leader_id` 等归属规则实现）
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.SELECT)`

返回示例（分页）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "list": [
      {
        "projectId": 1,
        "projectName": "示例项目",
        "projectCode": "PJT-001",
        "leader": "张三",
        "startTime": "2026-01-01",
        "endTime": "2026-12-31",
        "members": ["王五", "李四"],
        "projectStatus": "1"
      }
    ],
    "total": 100
  }
}
```

#### 3.1.2 新增项目接口

- 接口路径：`POST /api/project/create`
- 请求参数（Body，不包含 `id`/公共字段）：
```json
{
  "projectName": "string",
  "projectCode": "string",
  "leaderId": 1,
  "startTime": "yyyy-MM-dd",
  "endTime": "yyyy-MM-dd",
  "members": ["string"],
  "projectStatus": "string"
}
```
- 响应数据：`AjaxResult<Project>`
- 权限标识：`project_manage:project:add`
- 校验要点：
  - `projectCode` 唯一性（重复则抛出 `ServiceException`）
  - `endTime >= startTime`
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.INSERT)`

#### 3.1.3 编辑项目接口

- 接口路径：`PUT /api/project/update`
- 请求参数（Body，含 `id`）：
```json
{
  "id": 1,
  "projectName": "string",
  "projectCode": "string",
  "leaderId": 1,
  "startTime": "yyyy-MM-dd",
  "endTime": "yyyy-MM-dd",
  "members": ["string"],
  "projectStatus": "string"
}
```
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:project:edit`
- 校验要点：
  - 项目存在性校验
  - `projectCode` 唯一性（排除自身）
  - `endTime >= startTime`
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.UPDATE)`

#### 3.1.4 删除项目接口

- 接口路径：`DELETE /api/project/{id}`
- 请求参数（Path）：`id`（必填）
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:project:remove`
- 业务约束：
  - 级联删除关联数据（WBS 节点、任务、滚动计划、变更申请等按实现执行）
  - 逻辑删除项目（`del_flag`）
- 操作日志：`@Log(title="项目管理", businessType=BusinessType.DELETE)`

---

### 3.2 WBS 可视化管理

#### 3.2.1 获取 WBS 树接口

- 接口路径：`GET /api/wbs/tree`
- 请求参数（Query）：
  - `projectId`（必填）
- 响应数据：`AjaxResult<List<WbsNodeTree>>`
- 权限标识：`project_manage:wbs:tree`
- 数据权限：`@DataScope`（按项目/负责人数据归属实现）
- 操作日志：`@Log(title="WBS管理", businessType=BusinessType.SELECT)`

返回示例：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": [
    {
      "nodeId": 1,
      "wbsCode": "WBS-001",
      "nodeName": "示例节点",
      "nodeType": "1",
      "parentId": 0,
      "planStartTime": "2026-01-01",
      "planEndTime": "2026-03-31",
      "responsiblePerson": "张三",
      "children": []
    }
  ]
}
```

#### 3.2.2 新增 / 编辑 WBS 节点接口

- 接口路径：`POST /api/wbs/save`
- 请求参数（Body）：
```json
{
  "nodeId": 0,
  "wbsCode": "string",
  "nodeName": "string",
  "nodeType": "string",
  "parentId": 0,
  "planStartTime": "yyyy-MM-dd",
  "planEndTime": "yyyy-MM-dd",
  "responsiblePerson": "string"
}
```
- 响应数据：`AjaxResult<WbsNode>`
- 权限标识：`project_manage:wbs:save`
- 校验要点：
  - `planStartTime <= planEndTime`
  - WBS 编码唯一性校验
  - 父子节点时间范围关系（按实现规则校验）
- 操作日志：`@Log(title="WBS管理", businessType=BusinessType.INSERT_OR_UPDATE)`

#### 3.2.3 删除 WBS 节点接口

- 接口路径：`DELETE /api/wbs/delete`
- 请求参数（Query）：
  - `nodeId`（必填）
  - `projectId`（必填，用于权限校验/数据归属）
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:wbs:delete`
- 业务约束：
  - 节点是否允许删除（无子节点/无关联任务等按实现规则）
- 操作日志：`@Log(title="WBS管理", businessType=BusinessType.DELETE)`

#### 3.2.4 导入 WBS 接口

- 接口路径：`POST /api/wbs/import`
- 请求方式：`multipart/form-data`
- 请求字段：
  - `file`：Excel 文件（必填）
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:wbs:import`
- 业务逻辑：
  - 解析 Excel
  - 校验关键字段（编码/时间/父子关系等）
  - 出错时记录错误清单（如实现支持）
- 操作日志：`@Log(title="WBS管理", businessType=BusinessType.IMPORT)`

#### 3.2.5 导出 WBS 接口

- 接口路径：`GET /api/wbs/export`
- 请求参数（Query）：
  - `projectId`（必填）
- 响应数据：
  - 返回 Excel/PDF 二进制文件流
  - 通过 `Content-Disposition` 指定文件名
- 权限标识：`project_manage:wbs:export`
- 操作日志：`@Log(title="WBS管理", businessType=BusinessType.EXPORT)`

---

### 3.3 三年滚动计划

#### 3.3.1 关联里程碑接口

- 接口路径：`POST /api/plan/associateMilestone`
- 请求参数（Body）：
```json
{
  "projectId": 1,
  "milestoneIds": [1, 2, 3]
}
```
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:plan:milestone`
- 校验要点：
  - 项目存在性校验
  - 里程碑归属/数量/状态校验（按实现规则）
- 操作日志：`@Log(title="三年滚动计划", businessType=BusinessType.UPDATE)`

#### 3.3.2 保存滚动计划接口

- 接口路径：`POST /api/plan/save`
- 请求参数（Body）：
```json
{
  "planId": 0,
  "projectId": 1,
  "milestoneId": 1,
  "year": "2026",
  "keyEvent": "string",
  "expectedCompletionTime": "yyyy-MM-dd",
  "responsiblePerson": "string"
}
```
- 响应数据：`AjaxResult<RollingPlan>`
- 权限标识：`project_manage:plan:save`
- 校验要点：
  - 年度/预计完成时间合法性
  - 与里程碑时间范围匹配（按实现规则）
- 操作日志：`@Log(title="三年滚动计划", businessType=BusinessType.INSERT_OR_UPDATE)`

#### 3.3.3 发布滚动计划接口

- 接口路径：`POST /api/plan/publish`
- 请求参数（Body）：
```json
{
  "planId": 1,
  "version": "v1.0"
}
```
- 响应数据：`AjaxResult<Boolean>`
- 权限标识：`project_manage:plan:publish`
- 业务逻辑：
  - 更新计划状态为“已发布”
  - 触发审批流程（按实现）
- 操作日志：`@Log(title="三年滚动计划", businessType=BusinessType.PUBLISH)`

#### 3.3.4 版本管理接口

历史版本查询：

- 接口路径：`GET /api/plan/historyVersions`
- 请求参数（Query）：
  - `projectId`（必填）
- 响应数据：`AjaxResult<List<PlanHistoryVersion>>`
- 权限标识：`project_manage:plan:version`

版本对比：

- 接口路径：`POST /api/plan/compareVersions`
- 请求参数（Body）：
```json
{
  "projectId": 1,
  "version1": "v1.0",
  "version2": "v2.0"
}
```
- 响应数据：`AjaxResult<{differences: string}>`
- 权限标识：`project_manage:plan:version`

---

### 3.4 进度执行与任务管理

#### 3.4.1 获取任务列表接口

- 接口路径：`GET /api/task/list`
- 请求参数（Query）：
  - `projectId`（可选）
  - `leader`（可选）
  - `department`（可选）
  - `taskStatus`（可选）
  - `startTime`（可选，`yyyy-MM-dd`）
  - `endTime`（可选，`yyyy-MM-dd`）
  - `pageNum`（必填）
  - `pageSize`（必填）
- 响应数据：`TableDataInfo`
  - `data.list`：`Task` 列表
  - `data.total`：总条数
- 权限标识：`project_manage:task:list`
- 数据权限：`@DataScope`（按任务负责人/项目归属实现行级过滤）
- 操作日志：`@Log(title="任务管理", businessType=BusinessType.SELECT)`

返回示例（分页）：
```json
{
  "code": 0,
  "msg": "操作成功",
  "data": {
    "list": [
      {
        "taskId": 1,
        "projectId": 1,
        "wbsNodeId": 10,
        "taskName": "示例任务",
        "planStartTime": "2026-01-10",
        "planEndTime": "2026-02-10",
        "actualStartTime": "2026-01-12",
        "actualEndTime": "2026-02-08",
        "progress": 60,
        "status": "1",
        "leaderId": 1001,
        "progressDesc": "当前进度描述"
      }
    ],
    "total": 42
  }
}
```

---

## 4 附录：字段/枚举约定

1. `status`、`projectStatus`、`nodeType`、`taskStatus` 等枚举值必须与前端字典/下拉枚举保持一致（以若依/前端字典配置为准）
2. `id` 字段在数据库层为 `bigint`，接口层按前后端序列化后的数字/字符串一致性处理
3. 所有新增/编辑接口的必填字段必须在服务层完成非空校验与业务校验，禁止仅依赖前端

```json
{
    "code": 0,
    "msg": "操作成功",
    "data": {
        "list": [
            {
                "projectId": "string",
                "projectName": "string",
                "projectCode": "string",
                "leader": "string",
                "startTime": "string",
                "endTime": "string",
                "members": ["string"],
                "projectStatus": "string"
            }
        ],
        "total": 100
    }
}
```

- **业务逻辑**：根据请求参数查询项目列表，进行权限校验，仅返回当前用户有权限查看的项目。使用分页查询，提高查询效率。

#### 3.1.2 新增项目接口

- **接口路径**：`/project/create`
- **请求方式**：POST
- **请求参数**：

```json
{
    "projectName": "string",
    "projectCode": "string",
    "leader": "string",
    "startTime": "string",
    "endTime": "string",
    "members": ["string"],
    "projectStatus": "string"
}
```

- **参数说明**：

  - **projectName**：项目名称，必选。
  - **projectCode**：项目编号，必选，需唯一。
  - **leader**：负责人，必选。
  - **startTime**：项目开始时间，格式为 `yyyy - MM - dd`，必选。
  - **endTime**：项目结束时间，格式为 `yyyy - MM - dd`，必选。
  - **members**：项目成员列表，必选。
  - **projectStatus**：项目状态，对应前端定义的状态枚举值，必选。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "项目创建成功",
    "data": {
        "projectId": "string",
        "projectName": "string",
        "projectCode": "string",
        "leader": "string",
        "startTime": "string",
        "endTime": "string",
        "members": ["string"],
        "projectStatus": "string"
    }
}
```

- **业务逻辑**：校验项目编号的唯一性，保存项目信息到数据库，并记录操作日志。

#### 3.1.3 编辑项目接口

- **接口路径**：`/project/update`
- **请求方式**：PUT
- **请求参数**：

```json
{
    "projectId": "string",
    "projectName": "string",
    "projectCode": "string",
    "leader": "string",
    "startTime": "string",
    "endTime": "string",
    "members": ["string"],
    "projectStatus": "string"
}
```

- **参数说明**：

  - **projectId**：项目 ID，必选，用于定位要编辑的项目。
  - **其他参数**：同新增项目接口参数说明，可根据实际需求部分更新。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "项目编辑成功",
    "data": true
}
```

- **业务逻辑**：校验用户权限，根据项目 ID 更新项目信息到数据库，并记录操作日志。

#### 3.1.4 删除项目接口

- **接口路径**：`/project/{projectId}`
- **请求方式**：DELETE
- **请求参数**：通过路径参数传递 `projectId`
- **响应数据**：

```json
{
    "code": 0,
    "msg": "项目删除成功",
    "data": true
}
```

- **业务逻辑**：校验用户权限，删除指定项目及其相关联的 WBS 节点、任务等数据，并记录操作日志。

### 3.2 WBS 可视化工作分解模块

#### 3.2.1 获取 WBS 树接口

- **接口路径**：`/wbs/tree`
- **请求方式**：GET
- **请求参数**：

```json
{
    "projectId": "string"
}
```

- **参数说明**：**projectId**：项目 ID，必选，用于获取该项目的 WBS 树结构。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "操作成功",
    "data": [
        {
            "nodeId": "string",
            "wbsCode": "string",
            "nodeName": "string",
            "nodeType": "string",
            "parentId": "string",
            "planStartTime": "string",
            "planEndTime": "string",
            "responsiblePerson": "string",
            "children": []
        }
    ]
}
```

- **业务逻辑**：根据项目 ID 从数据库查询 WBS 节点数据，构建树形结构返回，并进行权限校验。

#### 3.2.2 新增 / 编辑 WBS 节点接口

- **接口路径**：`/wbs/save`
- **请求方式**：POST
- **请求参数**：

```json
{
    "nodeId": "string",
    "wbsCode": "string",
    "nodeName": "string",
    "nodeType": "string",
    "parentId": "string",
    "planStartTime": "string",
    "planEndTime": "string",
    "responsiblePerson": "string"
}
```

- **参数说明**：

  - **nodeId**：节点 ID，编辑时必填，新增时为空。
  - **wbsCode**：WBS 编码，必选，需唯一。
  - **nodeName**：节点名称，必选。
  - **nodeType**：节点类型，对应前端定义的类型枚举值，必选。
  - **parentId**：父节点 ID，根节点时为空，必选。
  - **planStartTime**：计划开始时间，格式为 `yyyy - MM - dd`，必选。
  - **planEndTime**：计划结束时间，格式为 `yyyy - MM - dd`，必选。
  - **responsiblePerson**：责任人，必选。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "操作成功",
    "data": {
        "nodeId": "string",
        "wbsCode": "string",
        "nodeName": "string",
        "nodeType": "string",
        "parentId": "string",
        "planStartTime": "string",
        "planEndTime": "string",
        "responsiblePerson": "string"
    }
}
```

- **业务逻辑**：校验节点数据的合法性，如父子节点时间范围、WBS 编码唯一性等，保存或更新节点信息到数据库，并记录操作日志。

#### 3.2.3 删除 WBS 节点接口

- **接口路径**：`/wbs/delete`
- **请求方式**：DELETE
- **请求参数**：

```json
{
    "nodeId": "string",
    "projectId": "string"
}
```

- **参数说明**：

  - **nodeId**：要删除的节点 ID，必选。
  - **projectId**：项目 ID，必选，用于权限校验。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "节点删除成功",
    "data": true
}
```

- **业务逻辑**：校验用户权限，检查节点是否可删除（如是否已更新进度、已关联滚动计划等），删除节点及所有子节点，并记录操作日志。

#### 3.2.4 导入 WBS 接口

- **接口路径**：`/wbs/import`
- **请求方式**：POST
- **请求参数**：通过 `multipart/form - data` 上传 Excel 文件
- **响应数据**：

```json
{
    "code": 0,
    "msg": "导入成功",
    "data": true
}
```

- **业务逻辑**：解析上传的 Excel 文件数据，校验数据合法性，批量保存 WBS 节点到数据库，记录操作日志及错误清单（如有错误）。

#### 3.2.5 导出 WBS 接口

- **接口路径**：`/wbs/export`
- **请求方式**：GET
- **请求参数**：

```json
{
    "projectId": "string"
}
```

- **参数说明**：**projectId**：项目 ID，必选，用于导出该项目的 WBS 数据。
- **响应数据**：返回 Excel 或 PDF 文件流，通过设置响应头 `Content - Disposition` 来指定文件名。

### 3.3 三年滚动计划模块

#### 3.3.1 关联里程碑接口

- **接口路径**：`/plan/associateMilestone`
- **请求方式**：POST
- **请求参数**：

```json
{
    "projectId": "string",
    "milestoneIds": ["string"]
}
```

- **参数说明**：

  - **projectId**：项目 ID，必选。
  - **milestoneIds**：勾选的里程碑 ID 列表，必选。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "关联成功",
    "data": true
}
```

- **业务逻辑**：校验用户权限，将勾选的里程碑与滚动计划关联，并记录操作日志。

#### 3.3.2 保存滚动计划接口

- **接口路径**：`/plan/save`
- **请求方式**：POST
- **请求参数**：

```json
{
    "planId": "string",
    "projectId": "string",
    "milestoneId": "string",
    "year": "string",
    "keyEvent": "string",
    "expectedCompletionTime": "string",
    "responsiblePerson": "string"
}
```

- **参数说明**：

  - **planId**：滚动计划 ID，编辑时必填，新增时为空。
  - **projectId**：项目 ID，必选。
  - **milestoneId**：里程碑 ID，必选。
  - **year**：年度，格式为 `yyyy`，必选。
  - **keyEvent**：关键事件名称，必选。
  - **expectedCompletionTime**：预计完成时间，格式为 `yyyy - MM - dd`，必选。
  - **responsiblePerson**：责任人，必选。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "保存成功",
    "data": {
        "planId": "string",
        "projectId": "string",
        "milestoneId": "string",
        "year": "string",
        "keyEvent": "string",
        "expectedCompletionTime": "string",
        "responsiblePerson": "string"
    }
}
```

- **业务逻辑**：校验计划数据的合法性，如事件时间范围、与里程碑时间匹配等，保存滚动计划到数据库，并记录操作日志。

#### 3.3.3 发布滚动计划接口

- **接口路径**：`/plan/publish`
- **请求方式**：POST
- **请求参数**：

```json
{
    "planId": "string",
    "version": "string"
}
```

- **参数说明**：

  - **planId**：滚动计划 ID，必选。
  - **version**：计划版本，必选。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "发布成功",
    "data": true
}
```

- **业务逻辑**：触发审批流程，更新计划状态为 “已发布”，记录操作日志。

#### 3.3.4 版本管理接口

- **获取历史版本接口**：`/plan/historyVersions`

  - **请求方式**：GET
  - **请求参数**：

```json
{
    "projectId": "string"
}
```

    - **响应数据**：

```json
{
    "code": 0,
    "msg": "操作成功",
    "data": [
        {
            "planId": "string",
            "version": "string",
            "updateTime": "string",
            "updateContent": "string"
        }
    ]
}
```

- **版本对比接口**：`/plan/compareVersions`

  - **请求方式**：POST
  - **请求参数**：

```json
{
    "projectId": "string",
    "version1": "string",
    "version2": "string"
}
```

    - **响应数据**：

```json
{
    "code": 0,
    "msg": "操作成功",
    "data": {
        "differences": "string"
    }
}
```

### 3.4 进度执行与任务管理模块

#### 3.4.1 获取任务列表接口

- **接口路径**：`/task/list`
- **请求方式**：GET
- **请求参数**：

```json
{
    "projectId": "string",
    "leader": "string",
    "department": "string",
    "taskStatus": "string",
    "startTime": "string",
    "endTime": "string",
    "pageNum": 1,
    "pageSize": 10
}
```

- **参数说明**：

  - **projectId**：项目 ID，可选，用于筛选指定项目的任务。
  - **leader**：负责人，可选，精确查询。
  - **department**：部门，可选，精确查询。
  - **taskStatus**：任务状态，对应前端定义的状态枚举值，可选。
  - **startTime**：任务开始时间范围的起始时间，格式为 `yyyy - MM - dd`，可选。
  - **endTime**：任务开始时间范围的结束时间，格式为 `yyyy - MM - dd`，可选。
  - **pageNum**：页码，从 1 开始，必选。
  - **pageSize**：每页记录数，必选。
- **响应数据**：

```json
{
    "code": 0,
    "msg": "操作成功",
    "data": {
        "list": [
```
-->