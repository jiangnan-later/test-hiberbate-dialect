# xugu-dialect 测试分层规划

当前测试项目已开始拆分为以下层次：

- `support/`
  - Hibernate 测试基建、事务辅助、SQL 捕获、DDL 收集
- `dialect/`
  - 方言直接单元测试，覆盖 `getLimitHandler()`、`getSqlAstTranslatorFactory()`、转义符、主键支持等
- `ddl/`
  - 建表 SQL 生成测试，覆盖类型注册、保留字转义、序列/表生成器相关 DDL
- `types/`
  - 字段类型映射集成测试，覆盖数值、字符、布尔、时间、UUID、枚举、二进制、Lob
- `paging/`
  - HQL 与 Native SQL 两条分页链路测试
- `regression/`
  - 已知缺陷回归用例，例如 `native query + for update + 分页`
- `id/`
  - 主键策略兼容性测试

后续建议继续补充：

- `crud/`
  - 按实体与查询特性拆分 CRUD、批量更新、事务回滚
- `function/`
  - 函数注册与函数 SQL 生成专项测试
- `locking/`
  - `nowait`、`skip locked`、悲观锁 SQL 兼容性测试
- `constraint/`
  - 唯一约束、非空约束、长度/精度边界异常测试
