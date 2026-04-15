# test-hiberbate-dialect

这是一个**仅用于测试**的 Hibernate 方言验证项目，目标是围绕私有方言包 `xugu-dialect` 做系统性验证，而不是提供业务功能或生产运行能力。

项目重点覆盖以下内容：

- `xugu-dialect` 在 Hibernate 6 环境下的基础可用性
- 实体映射、DDL 生成、分页 SQL、主键策略、保留字转义
- 方言扩展点、`LimitHandler`、SQL AST 分页链路、native SQL 分页链路
- 已知兼容性问题的回归测试与行为刻画

## 项目定位

- `src/main` 只保留测试需要复用的**共享实体、DAO、配置资源**。
- `src/test` 存放所有测试代码、测试专用实体、测试辅助工具和回归用例。
- 不提供正式应用入口；推荐通过 `mvn test` 或指定测试类运行。

## 目录结构

```text
src/
  main/
    java/com/example/test/
      dao/                     # 供测试复用的 DAO
      entity/                  # 供测试复用的基础实体
    resources/
      hibernate.cfg.xml        # Hibernate 连接与方言配置
      init-xugu.sql            # 初始化脚本
      cleanup.sql              # 清理脚本

  test/
    java/com/example/test/
      crud/                    # CRUD、批量操作、DAO 工作流测试
      ddl/                     # DDL/建表 SQL 测试
      dialect/                 # 方言接口/LimitHandler 单元测试
      entity/                  # 测试专用实体
      id/                      # 主键策略测试
      mapping/                 # 映射与保留字转义测试
      paging/                  # HQL/native 分页测试
      regression/              # 已知问题回归测试
      support/                 # SessionFactory、SQL 捕获、测试数据工厂等辅助代码
      types/                   # 字段类型覆盖测试

docs/
  xugu-dialect-test-plan.md    # 测试方案与覆盖规划
```

## 代码组织约定

### 共享代码

以下代码放在 `src/main`，作为测试共同依赖的“被测对象”：

- `entity/`：`User`、`Product`、`Order`、`OrderItem`
- `dao/`：`UserDAO`、`ProductDAO`、`BatchOperationDAO`
- `hibernate.cfg.xml`：数据库连接和默认方言配置

### 测试专用代码

以下代码只服务于测试，因此放在 `src/test`：

- `support/`：测试基建
  - `SessionFactoryBuilderSupport`
  - `AbstractIntegrationTest`
  - `SqlCaptureInspector`
  - `SchemaSqlCollector`
  - `TestDataFactory`
  - `TrackingXuguDialect`
- `entity/`：测试专用实体
  - 类型覆盖实体
  - Lob/保留字/主键策略实体
- `regression/`：用于刻画当前行为或已知兼容性问题

## 已覆盖测试内容

### 基础 DAO 工作流

- 基础 CRUD
- 条件查询
- 批量插入、批量更新、批量删除
- 分页查询
- 数据自动清理闭环

### 方言与 SQL 生成

- `XuguDialect` 扩展点检查
- `XuguLimitHandler` SQL 生成
- HQL 分页链路 SQL 断言
- native SQL 分页链路 SQL 断言
- `LimitHandler` 与 SQL AST translator 路径区分

### DDL 与映射

- 建表 SQL 生成
- 保留字表名/列名转义
- 主键策略：`IDENTITY`、`SEQUENCE`、`TABLE`、`AUTO`
- 常见字段类型映射
- Lob/大文本读写

### 回归场景

- `Time/LocalTime` 默认 `time(6)` 与虚谷实际标度限制
- native SQL `for update` + 分页组合行为

## 使用方式

### 1. 运行全部测试

```bash
mvn test
```

### 2. 运行指定测试类

```bash
mvn -Dtest=DaoWorkflowIT test
mvn -Dtest=HqlPaginationIT test
mvn -Dtest=XuguLimitHandlerUnitTest test
```

### 3. 运行指定分组测试

```bash
mvn -Dtest=*Pagination* test
mvn -Dtest=*Dialect* test
```

### 4. 生成大规模随机测试数据

项目已内置随机测试数据生成测试，执行后会在 `target/generated-test-data/random-dataset/` 下生成不少于 `1 万条` 的 UTF-8 CSV 数据集：

```bash
mvn -Dtest=RandomDatasetGenerationTest test
```

生成内容包括：

- `users.csv`
- `products.csv`
- `orders.csv`
- `order_items.csv`
- `type_coverage.csv`
- `dataset-manifest.md`

详细字段覆盖和数据设计说明见：[random-test-dataset.md](docs/random-test-dataset.md)

## 环境要求

- JDK 17 或以上
- Maven 3.6 或以上
- 可访问的虚谷数据库实例
- 本地 Maven 仓库已安装：
  - `com.xugudb:xugu-dialect:6.6.44`
  - `com.xugudb:xugu-jdbc:12.3.6`

## 运行条件

默认配置来自 [hibernate.cfg.xml](src/main/resources/hibernate.cfg.xml)，请确保以下信息可用：

- JDBC URL
- 用户名/密码
- `com.xugu.dialect.XuguDialect`
- 对应版本的虚谷 JDBC 驱动

多数集成测试会使用 `create-drop` 创建并销毁测试表结构；请不要直接指向生产库。

## 测试数据说明

- 测试数据统一使用唯一前缀生成，避免重复运行导致唯一约束冲突。
- 主要集成测试在用例结束后会自动删除自身创建的数据。
- 依赖 `create-drop` 的测试会在 `SessionFactory` 生命周期结束时自动回收表结构。

## 说明

- 旧的样例运行入口和重复测试辅助代码已移除，避免 `src/main` 与 `src/test` 职责混杂。
- 如果后续继续扩展测试，优先复用 `src/test/java/com/example/test/support` 下的基建，不要重复定义 `SessionFactory`、SQL 捕获器或测试数据工厂。
