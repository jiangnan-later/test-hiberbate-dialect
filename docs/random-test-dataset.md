# 随机测试数据集方案

该数据集用于当前测试项目中的功能验证、分页与排序测试、批量导入测试、性能压测前准备和字段映射验证。

## 目标

- 总数据量不少于 `10000` 条
- 所有记录均为随机生成，且保持可复现
- 覆盖主业务实体和扩展类型覆盖实体
- 输出结构清晰，便于直接导入或做离线校验

## 默认规模

- `users.csv`: `3000`
- `products.csv`: `2500`
- `orders.csv`: `2500`
- `order_items.csv`: `4500`
- `type_coverage.csv`: `3000`
- 总计: `15500`

## 字段覆盖

### users.csv

- 基础标识: `id`、`username`、`email`
- 字符串: `password`、`first_name`、`last_name`、`remark`
- 数值: `age`
- 布尔: `is_locked`
- 时间: `created_at`、`updated_at`
- 其他: `phone`、`vip_level`

### products.csv

- 字符串: `name`、`description`、`sku`、`category`
- 数值: `price`、`stock_quantity`、`rating`、`weight_kg`
- 布尔: `is_active`
- 时间: `created_at`、`updated_at`

### orders.csv

- 关联字段: `user_id`
- 字符串: `order_number`、`status`、`shipping_address`、`payment_method`、`note`
- 数值: `total_amount`
- 时间: `order_date`

### order_items.csv

- 关联字段: `order_id`、`product_id`
- 数值: `quantity`、`unit_price`、`discount_amount`、`total_price`

### type_coverage.csv

- 数值类型: `primitive_byte`、`small_number`、`int_number`、`long_number`、`float_number`、`double_number`、`precise_amount`
- 字符与文本: `fixed_char`、`short_text`、`unicode_text`、`large_text`
- 布尔类型: `primitive_flag`、`wrapper_flag`
- 日期时间: `sql_date`、`sql_time`、`sql_timestamp`、`local_date`、`local_time`、`local_date_time`
- 其他常见类型: `uuid_value`、`status`
- 扩展场景: `json_payload`、`binary_base64`、`nullable_text`、`nullable_amount`

## 随机策略

- 使用固定随机种子默认生成，既能保证“随机性”，又能保证问题可复现
- 字符串包含中英文混合内容、特殊字符、空值和长文本
- 数值包含随机分布值与部分边界值
- 时间字段分布在多个年份区间内
- 二进制字段使用 Base64 表达，便于文本化保存

## 输出位置

执行测试后，默认输出到：

```text
target/generated-test-data/random-dataset/
```

包含：

- `users.csv`
- `products.csv`
- `orders.csv`
- `order_items.csv`
- `type_coverage.csv`
- `dataset-manifest.md`

## 示例

```csv
"id","username","email","password","first_name","last_name","age","phone","vip_level","is_locked","created_at","updated_at","remark"
"1","user_1_a1b2c3","user_1_a1b2c3@example.com","Pwd@abc123xyz9","安","Smith","29","13812345678","V2","false","2024-06-03T11:15:29","2024-08-12T10:24:51","USER-1-special_'""_%-北京"
```

```csv
"id","case_code","primitive_byte","small_number","int_number","long_number","float_number","double_number","precise_amount","fixed_char","short_text","unicode_text","large_text","primitive_flag","wrapper_flag","sql_date","sql_time","sql_timestamp","local_date","local_time","local_date_time","uuid_value","status","json_payload","binary_base64","nullable_text","nullable_amount"
"1","TC-1","127","32767","2147483646","9223372036854775806","3.4028234E37","1.7976931348623158E307","99999999.9999","A","CASE-1-中英Mixed123","随机内容-北京-special_'""_%-ab12z","TYPE-1-...","false","false","2025-01-01","12:30:15","2025-01-01T12:30:15","2025-01-03","12:39:30","2025-01-15T14:20:15","123e4567-e89b-12d3-a456-426614174000","ACTIVE","{""caseCode"":""TC-1"",""active"":false,""tags"":[""电子产品"",""PAID""]}","QklOQVJZX0RBVEE=","TYPE-1-remark","123.4567"
```
