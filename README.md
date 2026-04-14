# Hibernate 6 自定义方言测试项目

这是一个完整的 Hibernate 6 测试项目，用于测试自定义方言的功能，包括增删改查和批量操作。

## 项目结构

```
src/main/java/com/example/test/
├── entity/                 # 实体类
│   ├── User.java          # 用户实体
│   ├── Product.java       # 产品实体
│   └── Order.java         # 订单实体
├── dao/                   # 数据访问层
│   ├── AbstractDAO.java   # 抽象DAO基类
│   ├── UserDAO.java       # 用户DAO
│   ├── ProductDAO.java    # 产品DAO
│   └── BatchOperationDAO.java # 批量操作DAO
├── util/                  # 工具类
│   └── HibernateUtil.java  # Hibernate工具类
└── MainTest.java          # 主测试类

src/test/java/com/example/test/
└── HibernateDialectTest.java  # JUnit测试类

src/main/resources/
└── hibernate.cfg.xml      # Hibernate配置文件
```

## 功能特性

### 1. 基本增删改查
- 创建、读取、更新、删除操作
- 按条件查询
- 分页查询
- 排序查询
- 计数查询

### 2. 批量操作
- 批量插入
- 批量更新
- 批量删除
- 批量条件更新
- 事务管理

### 3. 高级查询
- 复杂条件查询
- 范围查询
- 模糊查询
- 聚合查询
- 自定义函数查询

## 环境要求

- JDK 17+
- Maven 3.6+
- xuguDB V12

## 配置说明

### 数据库配置
修改 `src/main/resources/hibernate.cfg.xml` 中的数据库连接信息:

## 运行测试

### 1. 编译项目
```bash
mvn clean compile
```

### 2. 运行主测试
```bash
mvn exec:java -Dexec.mainClass="com.example.test.MainTest"
```

### 3. 运行 JUnit 测试
```bash
mvn test
```

## 测试内容

### 1. 基本功能测试
- 用户实体的增删改查
- 产品实体的增删改查
- 按条件查询
- 分页查询

### 2. 自定义方言测试
- 自定义函数调用
- 方言特性支持
- SQL 生成验证

### 3. 批量操作测试
- 批量插入 50+ 用户
- 批量插入 20+ 产品
- 批量更新操作
- 批量删除操作

### 4. 高级查询测试
- 复杂条件查询
- 聚合查询
- 排序和分页
- 自定义函数查询

## 注意事项

1. 确保数据库连接信息正确
2. 测试前请备份数据库（如果使用真实数据库）
3. 默认配置使用 `create-drop` 模式，会重建表结构
4. 批量操作使用事务管理，确保数据一致性
5. 自定义函数需要在数据库中实际存在

## 扩展建议

1. 添加更多实体类和关联关系
2. 实现更复杂的自定义函数
3. 添加性能测试
4. 支持其他数据库方言
5. 添加缓存测试
6. 实现乐观锁和悲观锁测试

## 依赖版本

- Hibernate: 6.4.4.Final
- MySQL Connector: 8.0.33
- xugu-jdbc: 12.3.6
- xugu-dialect: 6.6.44
- JUnit: 5.10.0
- SLF4J + Logback: 2.0.9 / 1.4.11
