# 数据库初始化指南

## 快速开始

### 1. 使用 MySQL Workbench 或命令行

```bash
# 连接到 MySQL
mysql -u root -p

# 执行初始化脚本
source /path/to/project/src/main/resources/init.sql
```

### 2. 使用 Maven 执行（需要配置）

在 `pom.xml` 中添加 SQL 插件：

```xml
<plugin>
    <groupId>org.codehaus.mojo</groupId>
    <artifactId>sql-maven-plugin</artifactId>
    <version>1.5</version>
    <dependencies>
        <dependency>
            <groupId>mysql</groupId>
            <artifactId>mysql-connector-java</artifactId>
            <version>8.0.33</version>
        </dependency>
    </dependencies>
    <configuration>
        <driver>com.mysql.cj.jdbc.Driver</driver>
        <url>jdbc:mysql://localhost:3306/?useSSL=false&amp;serverTimezone=UTC</url>
        <username>root</username>
        <password>your_password</password>
        <autocommit>true</autocommit>
        <srcFiles>
            <srcFile>src/main/resources/init.sql</srcFile>
        </srcFiles>
    </configuration>
</plugin>
```

然后执行：
```bash
mvn sql:execute
```

## 数据库结构

### 表结构

1. **users** - 用户表
   - id: 主键，自增
   - username: 用户名，唯一
   - email: 邮箱，唯一
   - password: 密码
   - first_name, last_name: 姓名
   - age: 年龄
   - created_at, updated_at: 时间戳

2. **products** - 产品表
   - id: 主键，自增
   - name: 产品名称
   - description: 产品描述
   - price: 价格
   - stock_quantity: 库存数量
   - sku: 产品编码，唯一
   - category: 分类
   - is_active: 是否活跃

3. **orders** - 订单表
   - id: 主键，自增
   - user_id: 用户ID，外键
   - order_number: 订单号，唯一
   - total_amount: 总金额
   - status: 订单状态
   - order_date: 订单日期
   - shipping_address: 配送地址

4. **order_items** - 订单项表
   - id: 主键，自增
   - order_id: 订单ID，外键
   - product_id: 产品ID，外键
   - quantity: 数量
   - unit_price: 单价
   - total_price: 总价

### 视图

1. **user_order_summary** - 用户订单汇总视图
2. **product_sales_summary** - 产品销售汇总视图

### 存储过程

1. **UpdateUserAge** - 更新用户年龄
2. **UpdateProductPrice** - 更新产品价格

## 初始数据

### 用户数据
- 7 个基础用户
- 5 个批量测试用户
- 5 个函数测试用户
- 11 个额外测试用户

### 产品数据
- 10 个基础产品
- 5 个批量测试产品
- 10 个额外测试产品
- 5 个特殊产品（缺货、停产等）

### 订单数据
- 5 个基础订单
- 10 个额外订单
- 对应的订单项数据

## 清理和重置

### 清理所有数据
```bash
mysql -u root -p -e "source src/main/resources/cleanup.sql"
```

### 重新初始化
```bash
mysql -u root -p -e "source src/main/resources/cleanup.sql"
mysql -u root -p -e "source src/main/resources/init.sql"
mysql -u root -p -e "source src/main/resources/test-data.sql"
```

## 测试自定义函数

初始化后，你可以测试以下自定义函数：

```sql
-- 测试字符串函数
SELECT custom_upper(username) FROM users LIMIT 5;
SELECT custom_concat(first_name, ' ', last_name) FROM users LIMIT 5;

-- 测试日期函数
SELECT custom_date_format(created_at, '%Y-%m-%d') FROM users LIMIT 5;
SELECT custom_now();

-- 测试数学函数
SELECT custom_round(price, 2) FROM products LIMIT 5;
SELECT custom_mod(age, 10) FROM users WHERE age IS NOT NULL LIMIT 5;

-- 测试条件函数
SELECT custom_ifnull(age, 0) FROM users LIMIT 5;
SELECT custom_coalesce(first_name, '未知') FROM users LIMIT 5;
```

## 注意事项

1. **字符集**: 使用 utf8mb4 支持完整的 Unicode 字符
2. **索引**: 为常用查询字段添加了索引
3. **外键**: 设置了适当的外键约束和级联删除
4. **存储引擎**: 使用 InnoDB 支持事务
5. **时间戳**: 自动管理创建和更新时间

## 性能优化建议

1. **批量插入**: 使用批量插入脚本而不是单条插入
2. **索引优化**: 根据实际查询模式调整索引
3. **分区**: 对于大数据量考虑表分区
4. **缓存**: 启用适当的 Hibernate 缓存
5. **连接池**: 配置合适的数据库连接池大小
