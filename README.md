                    

## 📦 部署指南

### 环境要求

- **JDK**: 17 或 21
- **MySQL**: 8.0+ (支持多数据库，详见文档)
- **Redis**: 6.2+ (推荐 7.x)
- **Maven**: 3.8+ (推荐 3.9+)
- **Node.js**: 18+ (前端项目)

### 快速部署

#### 方式一：Docker Compose 一键部署（推荐）

项目提供了完整的 Docker Compose 编排配置，可一键启动所有服务。

```bash
# 1. 克隆项目
git clone https://gitee.com/dromara/RuoYi-Vue-Plus.git
cd RuoYi-Vue-Plus

# 2. 初始化数据库
# 创建数据库 ry-vue
# 执行 SQL 文件: script/sql/ry_vue_5.X.sql
# 执行 SQL 文件: script/sql/ry_job.sql (如需定时任务功能)
# 执行 SQL 文件: script/sql/ry_workflow.sql (如需工作流功能)

# 3. 修改数据库配置
# 编辑 ruoyi-admin/src/main/resources/application-dev.yml
# 修改 MySQL 连接信息（默认: root/root）

# 4. 修改 Redis 配置
# 编辑 ruoyi-admin/src/main/resources/application-dev.yml
# 修改 Redis 连接信息（默认: localhost:6379, 密码: ruoyi123）

# 5. 编译打包
mvn clean package -DskipTests

# 6. 启动服务
cd script/docker
docker-compose up -d
```

**说明**：
- Docker Compose 会自动启动以下服务：
  - MySQL 8.0 数据库
  - Redis 7.2.8 缓存
  - MinIO 对象存储
  - Nginx Web 服务器
  - RuoYi-Server 应用服务（支持多实例）
  - Monitor 监控中心
  - SnailJob 分布式任务调度中心

#### 方式二：本地手动部署

##### 1. 数据库初始化

```bash
# 创建数据库
CREATE DATABASE `ry-vue` DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

# 导入初始化脚本
mysql -u root -p ry-vue < script/sql/ry_vue_5.X.sql
mysql -u root -p ry-vue < script/sql/ry_job.sql    # 定时任务
mysql -u root -p ry-vue < script/sql/ry_workflow.sql # 工作流
```

##### 2. 修改配置文件

编辑 `ruoyi-admin/src/main/resources/application-dev.yml`：

```yaml
# 数据源配置
spring:
  datasource:
    dynamic:
      datasource:
        master:
          url: jdbc:mysql://localhost:3306/ry-vue?useUnicode=true&characterEncoding=utf8&zeroDateTimeBehavior=convertToNull&useSSL=true&serverTimezone=GMT%2B8&autoReconnect=true&rewriteBatchedStatements=true&allowPublicKeyRetrieval=true&nullCatalogMeansCurrent=true
          username: root
          password: root  # 修改为你的 MySQL 密码

# Redis配置
spring.data:
  redis:
    host: localhost
    port: 6379
    password: ruoyi123  # 修改为你的 Redis 密码
```

##### 3. 编译打包

```bash
# 根目录执行
mvn clean package -DskipTests

# 打包成功后，jar文件位于: ruoyi-admin/target/ruoyi-admin.jar
```

##### 4. 启动服务

**Windows 系统**：
```bash
cd ruoyi-admin
# 方式一：使用批处理脚本
..\script\bin\ry.bat

# 方式二：直接运行
java -jar target/ruoyi-admin.jar
java -jar .\target\ruoyi-admin.jar
```

**Linux/Mac 系统**：
```bash
cd ruoyi-admin
# 方式一：使用脚本
../script/bin/ry.sh start

# 方式二：直接运行
nohup java -jar target/ruoyi-admin.jar > logs/output.log 2>&1 &
```

##### 5. 停止服务

```bash
# Windows
..\script\bin\ry.bat
# 选择 [2] 关闭

# Linux/Mac
../script/bin/ry.sh stop
```

#### 方式三：Docker 单容器部署

```bash
# 1. 构建镜像
docker build -f ruoyi-admin/Dockerfile -t ruoyi-server:5.6.0 .

# 2. 运行容器
docker run -d \
  --name ruoyi-server \
  -p 8080:8080 \
  -e SPRING_DATASOURCES_PRIMARY.URL="jdbc:mysql://your-host:3306/ry-vue" \
  -e SPRING_DATASOURCES.PRIMARY.USERNAME="root" \
  -e SPRING_DATASOURCES.PRIMARY.PASSWORD="root" \
  -e SPRING.DATA.REDIS.HOST="your-redis-host" \
  -e SPRING.DATA.REDIS.PORT="6379" \
  -e SPRING.DATA.REDIS.PASSWORD="ruoyi123" \
  ruoyi-server:5.6.0
```

### 前端项目部署

#### 1. 克隆前端项目

```bash
git clone https://gitee.com/JavaLionLi/plus-ui.git
cd plus-ui
```

#### 2. 安装依赖

```bash
# 使用 pnpm (推荐)
pnpm install

# 或使用 npm
npm install

# 或使用 yarn
yarn install
```

#### 3. 配置环境变量

编辑 `.env` 文件：

```bash
# API 基础路径
VITE_BASE_URL=/admin-api

# 其他配置保持默认即可
```

#### 4. 开发运行

```bash
pnpm run dev
```

#### 5. 生产构建

```bash
pnpm run build
```

构建后的文件位于 `dist` 目录，可使用 Nginx 部署：

```nginx
server {
    listen 80;
    server_name your-domain.com;
    
    location / {
        root /path/to/plus-ui/dist;
        index index.html;
        try_files $uri $uri/ /index.html;
    }
    
    location /admin-api {
        proxy_pass http://localhost:8080;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
    }
}
```

### 常见问题

#### 1. 端口冲突

如果端口已被占用，可以修改配置：

```yaml
# application.yml
server:
  port: 8080  # 修改为你需要的端口
```

#### 2. 数据库连接失败

检查：
- MySQL 服务是否启动
- 数据库名称是否正确
- 用户名密码是否正确
- 防火墙是否允许 3306 端口

#### 3. Redis 连接失败

检查：
- Redis 服务是否启动
- Redis 密码是否正确
- 防火墙是否允许 6379 端口

#### 4. 启动内存不足

调整 JVM 参数：

```bash
# 修改 script/bin/ry.sh 或 ry.bat 中的 JVM_OPTS
JVM_OPTS="-Xms512m -Xmx1024m"  # 根据服务器内存调整
```

### 高可用部署

#### 1. 多实例部署

使用 Docker Compose 可轻松部署多实例：

```yaml
ruoyi-server1:
  image: ruoyi/ruoyi-server:5.6.0
  environment:
    SERVER_PORT: 8080

ruoyi-server2:
  image: ruoyi/ruoyi-server:5.6.0
  environment:
    SERVER_PORT: 8081
```

#### 2. 负载均衡

使用 Nginx 配置负载均衡：

```nginx
upstream ruoyi-server {
    server localhost:8080 weight=1;
    server localhost:8081 weight=1;
}

location /admin-api {
    proxy_pass http://ruoyi-server;
}
```

### 监控与日志

#### 1. 应用监控

访问监控中心：`http://localhost:9090/admin`

#### 2. 日志查看

```bash
# 控制台日志
logs/sys-console.log

# 应用日志
logs/ruoyi-admin.log
```

#### 3. SkyWalking 链路追踪

取消 `Dockerfile` 中 SkyWalking 相关注释，配置 APM 监控。

### 版本升级

1. 备份当前数据库
2. 备份配置文件
3. 拉取新版本代码
4. 执行增量 SQL 脚本（`script/sql/update/`）
5. 重新编译打包
6. 启动服务

详细升级指南请参考：[https://plus-doc.dromara.org/#/ruoyi-vue-plus/quickstart/deploy](https://plus-doc.dromara.org/#/ruoyi-vue-plus/quickstart/deploy)

## 软件架构图

![Plus部署架构图](https://foruda.gitee.com/images/1678981882624240692/ae2a3f3e_1766278.png "Plus部署架构图.png")

## 如何参与贡献

[参与贡献的方式 https://plus-doc.dromara.org/#/common/contribution](https://plus-doc.dromara.org/#/common/contribution)

## 捐献作者
作者为兼职做开源,平时还需要工作,如果帮到了您可以请作者吃个盒饭  
<img src="https://foruda.gitee.com/images/1678975784848381069/d8661ed9_1766278.png" width="300px" height="450px" />
<img src="https://foruda.gitee.com/images/1678975801230205215/6f96229d_1766278.png" width="300px" height="450px" />

## 演示图例

|                                                                                            |                                                                                            |
|--------------------------------------------------------------------------------------------|--------------------------------------------------------------------------------------------|
| ![输入图片说明](https://foruda.gitee.com/images/1680077524361362822/270bb429_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680077619939771291/989bf9b6_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680077681751513929/1c27c5bd_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680077721559267315/74d63e23_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680077765638904515/1b75d4a6_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078026375951297/eded7a4b_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078237104531207/0eb1b6a7_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078254306078709/5931e22f_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078287971528493/0b9af60a_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078308138770249/8d3b6696_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078352553634393/db5ef880_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078378238393374/601e4357_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078414983206024/2aae27c1_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078446738419874/ecce7d59_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078475971341775/149e8634_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078491666717143/3fadece7_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078558863188826/fb8ced2a_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078574561685461/ae68a0b2_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078594932772013/9d8bfec6_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078626493093532/fcfe4ff6_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078643608812515/0295bd4f_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078685196286463/d7612c81_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078703877318597/56fce0bc_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078716586545643/b6dbd68f_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078734103217688/eb1e6aa6_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078759131415480/73c525d8_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078779416197879/75e3ed02_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078802329118061/77e10915_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078893627848351/34a1c342_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078928175016986/f126ec4a_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680078941718318363/b68a0f72_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680078963175518631/3bb769a1_1766278.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1735829153637063344/3c21fd4c_1419627.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1735829181303499815/4522cefa_1419627.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1735829377205259767/76a705d7_1419627.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1722959592856812900/e2d0d342_1419627.png "屏幕截图") |
| ![输入图片说明](https://foruda.gitee.com/images/1680079274333484664/4dfdc7c0_1766278.png "屏幕截图") | ![输入图片说明](https://foruda.gitee.com/images/1680079290467458224/d6715fcf_1766278.png "屏幕截图") |












