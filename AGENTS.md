# Project Guidelines

## Scope And Priority
- This repository is a full-stack monorepo: backend in RuoYi modules and frontend in Vueplus-ui.
- Follow existing detailed specs by linking, not duplicating:
  - Backend requirement baseline: docs/AGENTS.md
  - API contract baseline: docs/API接口规范.md
  - Process baseline: docs/Process.md
  - Frontend requirement baseline: Vueplus-ui/docs/AGENTS.md
- If rules conflict, use the stricter RuoYi framework constraints and existing project docs above.

## Architecture
- Backend entry: ruoyi-admin (Spring Boot app packaging and runtime).
- Shared framework capabilities: ruoyi-common/* (security, mybatis, logging, redis, tenant, etc.).
- Business modules live in: ruoyi-modules/* and ruoyi-extend/*.
- Frontend app: Vueplus-ui (Vue3 + TypeScript + Element Plus + Vite
## Build And Test
- Backend prerequisites: JDK 17+, Maven 3.8+, MySQL 8+, Redis 6.2+.
- Backend build (repo root):
  - mvn clean package -DskipTests
- Backend run:
  - java -jar ruoyi-admin/target/ruoyi-admin.jar
- Backend tests (when needed):
  - mvn test -DskipTests=false
- Frontend prerequisites: Node.js >= 20.15.0, npm >= 8.19.0.
- Frontend install:
  - cd Vueplus-ui && npm install --registry=https://registry.npmmirror.com
- Frontend dev:
  - npm run dev
- Frontend build/lint:
  - npm run build:prod
  - npm run lint:eslint

## Database And Env Setup
- Initialize DB before first backend run:
  - script/sql/ry_vue_5.X.sql
  - script/sql/ry_job.sql (if job module needed)
  - script/sql/ry_workflow.sql (if workflow module needed)
- Update local connection settings in ruoyi-admin/src/main/resources/application-dev.yml.
- Never hardcode credentials, hosts, or tokens in code.

## Backend Coding Conventions
- Do not modify framework core modules unless explicitly required and approved:
  - ruoyi-common/*
  - existing core security/auth foundations in ruoyi-system
- Keep business code in module scope (controller/service/mapper/domain layering).
- Enforce permission and data scope on business endpoints:
  - @PreAuthorize with explicit permission keys
  - data-scope/data-permission annotations for list queries
- Use standard response wrappers only:
  - AjaxResult for single-result APIs
  - TableDataInfo for paged lists
- For create/update/delete operations:
  - add @Transactional(rollbackFor = Exception.class)
  - add @Log with proper BusinessType
- Throw ServiceException for business rule violations.

## Frontend Coding Conventions
- Reuse existing request and permission systems in Vueplus-ui.
- Keep API layer in Vueplus-ui/src/api and views/components in corresponding module directories.
- Do not bypass backend permission model from frontend logic.
- Keep UI changes aligned with existing Element Plus and project conventions.

## Common Pitfalls
- Frontend proxy assumes backend availability (commonly localhost:8080); verify vite config and backend port.
- Missing DB scripts cause startup/runtime errors in job/workflow features.
- Node or JDK version mismatch leads to build failures.

## Docs Map (Link, Do Not Embed)
- Project overview and deployment: README.md
- Backend requirement spec: docs/AGENTS.md
- API规范: docs/API接口规范.md
- Process docs: docs/Process.md
- Frontend requirement spec: Vueplus-ui/docs/AGENTS.md
- Frontend usage: Vueplus-ui/README.md
