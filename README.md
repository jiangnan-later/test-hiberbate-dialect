# test-hiberbate-dialect

这是一个用于验证 `xugu-dialect` 在 Hibernate 6 环境下行为的测试项目，重点覆盖：

- Hibernate 方言基础能力
- 实体映射、建表、主键策略
- 保留字转义与常见 SQL 生成
- 常见字段类型与 xuguDB 原生类型
- 随机大数据量测试数据生成

## 当前测试原则

当前仓库里的 DDL 相关测试，已经不再是“只生成 SQL 字符串做断言”。

- `src/test/java/com/example/test/ddl/DdlSqlGenerationUnitTest.java`
  - 会真实连接数据库
  - 会真实触发表创建
  - 会对普通表、保留字表、主键生成策略表执行批量 CRUD
- `src/test/java/com/example/test/ddl/XuguFullTypeDdlCoverageUnitTest.java`
  - 会真实创建 `xugu_full_type_ddl_cases`
  - 会对代表性原生类型执行批量 `insert/update/select/delete`
- `src/test/java/com/example/test/types/XuguNativeTypeExecutionIT.java`
  - 会逐个类型真实执行 `create table ... payload <type>`
  - 会真实创建宽表并执行原生 CRUD

如果你查看数据库日志，应该能看到这些测试实际发出的 `create table`、`insert`、`update`、`select`、`delete`、`drop table`。

## 类型覆盖

### Hibernate 映射回读

`src/test/java/com/example/test/types/TypeCoverageIT.java` 当前覆盖：

- `byte` / `short` / `int` / `long`
- `float` / `double` / `BigDecimal`
- `char` / `String`
- `boolean`
- `Date` / `Time` / `Timestamp`
- `LocalDate` / `LocalTime` / `LocalDateTime`
- `UUID`
- 枚举字符串
- `byte[]`
- `Blob` / `Clob`

### xuguDB 原生类型建表与执行

`src/test/java/com/example/test/entity/XuguFullTypeDdlEntity.java` 与相关测试已经覆盖你提供的已命名系统类型，包括：

- `BOOLEAN`
- `TINYINT`
- `SMALLINT`
- `INTEGER`
- `BIGINT`
- `NUMERIC`
- `FLOAT`
- `DOUBLE`
- `DATE`
- `TIME`
- `TIME WITH TIME ZONE`
- `DATETIME`
- `DATETIME WITH TIME ZONE`
- 全部 `INTERVAL` 子类型
- `ROWVERSION`
- `GUID`
- `CHAR`
- `CLOB`
- `BINARY`
- `BLOB`
- `ROWID`
- `JSON`
- `POINT`
- `LSEG`
- `LINE`
- `BOX`
- `PATH`
- `POLYGON`
- `CIRCLE`
- `BIT`
- `VARBIT`
- `XML`

说明：

- `NULL` 属于系统伪类型，不适合作为普通列类型做建表断言。
- 你给出的 `TYPE_ID = 44` 没有类型名，无法稳定构造“按类型名断言”的测试，因此只保留说明，不伪造覆盖。

## 随机数据集

`src/test/java/com/example/test/support/RandomDatasetGenerator.java` 现在生成更大规模的随机测试数据：

- `users.csv`: 4500 行
- `products.csv`: 3500 行
- `orders.csv`: 3500 行
- `order_items.csv`: 6500 行
- `type_coverage.csv`: 4500 行

总数据量不少于 22000 行。

对应校验测试：

- `src/test/java/com/example/test/dataset/RandomDatasetGenerationTest.java`

生成目录：

- `target/generated-test-data/random-dataset`

## 运行方式

运行全部测试：

```bash
mvn test
```

只跑真实 DDL 与原生执行相关测试：

```bash
mvn "-Dtest=DdlSqlGenerationUnitTest,XuguFullTypeDdlCoverageUnitTest,XuguNativeTypeExecutionIT" test
```

只跑 Hibernate 类型映射测试：

```bash
mvn "-Dtest=TypeCoverageIT" test
```

只跑随机数据集测试：

```bash
mvn "-Dtest=RandomDatasetGenerationTest" test
```

## 环境要求

- JDK 17+
- Maven 3.6+
- 可访问的 xuguDB 实例
- 本地 Maven 仓库已安装：
  - `com.xugudb:xugu-dialect:6.6.44`
  - `com.xugudb:xugu-jdbc:12.3.6`

## 数据库配置

默认连接配置来自 `src/main/resources/hibernate.cfg.xml`：

- JDBC Driver: `com.xugu.cloudjdbc.Driver`
- JDBC URL: `jdbc:xugu://127.0.0.1:5138/TEST_DB`
- Username: `SYSDBA`
- Password: `SYSDBA`
- Dialect: `com.xugu.dialect.XuguDialect`

大多数集成测试会使用 `create-drop` 自动建表和清理，请不要直接指向生产库。
