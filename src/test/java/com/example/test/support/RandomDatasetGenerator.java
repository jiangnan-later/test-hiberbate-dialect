package com.example.test.support;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.Comparator;
import java.util.Random;
import java.util.UUID;

public final class RandomDatasetGenerator {

    public static final long DEFAULT_SEED = 2026041501L;
    public static final int USER_COUNT = 4_500;
    public static final int PRODUCT_COUNT = 3_500;
    public static final int ORDER_COUNT = 3_500;
    public static final int ORDER_ITEM_COUNT = 6_500;
    public static final int TYPE_COVERAGE_COUNT = 4_500;

    private static final String[] FIRST_NAME_PARTS = {
            "安", "博", "晨", "达", "恩", "峰", "国", "华", "嘉", "凯",
            "琳", "明", "楠", "欧", "鹏", "倩", "然", "松", "彤", "雯",
            "Xia", "Liam", "Noah", "Emma", "Olivia", "Mia", "Ava", "Ethan"
    };
    private static final String[] LAST_NAME_PARTS = {
            "赵", "钱", "孙", "李", "周", "吴", "郑", "王", "陈", "刘",
            "Smith", "Brown", "Taylor", "Clark", "Lee", "Walker", "Hall"
    };
    private static final String[] CITY_PARTS = {
            "北京", "上海", "深圳", "广州", "杭州", "成都", "西安", "武汉",
            "Nanjing", "Suzhou", "Chengdu", "Qingdao"
    };
    private static final String[] STREET_PARTS = {
            "中山路", "解放大道", "科技园一路", "人民南路", "滨江大道", "创新路",
            "Liberty Ave", "Sunrise Road", "Maple Street", "Harmony Lane"
    };
    private static final String[] PRODUCT_ADJECTIVES = {
            "智能", "轻量", "专业", "旗舰", "便携", "家用", "商用", "工业级",
            "Classic", "Pro", "Air", "Ultra", "Prime", "Eco"
    };
    private static final String[] PRODUCT_NOUNS = {
            "键盘", "鼠标", "显示器", "路由器", "硬盘", "耳机", "摄像头", "音箱",
            "Notebook", "Tablet", "Dock", "Switch", "Sensor", "Scanner"
    };
    private static final String[] PRODUCT_CATEGORIES = {
            "电子产品", "办公设备", "网络设备", "音视频", "存储设备", "工业配件", "家居周边"
    };
    private static final String[] ORDER_STATUSES = {
            "PENDING", "PAID", "PROCESSING", "SHIPPED", "DELIVERED", "CANCELLED", "REFUNDED"
    };
    private static final String[] TYPE_STATUSES = {
            "ACTIVE", "INACTIVE", "ARCHIVED", "SUSPENDED"
    };
    private static final String[] DOMAINS = {
            "example.com", "mail.test", "demo.local", "sample.cn", "qa.internal"
    };
    private static final String[] SPECIAL_TOKENS = {
            "special_'\"_%", "含空格 mixed content", "中英Mixed123", "[]{}()<>", "tab\\tmarker"
    };

    public DatasetSummary generate(Path outputDirectory) throws IOException {
        return generate(outputDirectory, DEFAULT_SEED);
    }

    public DatasetSummary generate(Path outputDirectory, long seed) throws IOException {
        recreateDirectory(outputDirectory);

        Random random = new Random(seed);
        Path usersFile = outputDirectory.resolve("users.csv");
        Path productsFile = outputDirectory.resolve("products.csv");
        Path ordersFile = outputDirectory.resolve("orders.csv");
        Path orderItemsFile = outputDirectory.resolve("order_items.csv");
        Path typeCoverageFile = outputDirectory.resolve("type_coverage.csv");
        Path manifestFile = outputDirectory.resolve("dataset-manifest.md");

        writeUsers(usersFile, random);
        writeProducts(productsFile, random);
        writeOrders(ordersFile, random);
        writeOrderItems(orderItemsFile, random);
        writeTypeCoverage(typeCoverageFile, random);

        DatasetSummary summary = new DatasetSummary(
                seed,
                USER_COUNT,
                PRODUCT_COUNT,
                ORDER_COUNT,
                ORDER_ITEM_COUNT,
                TYPE_COVERAGE_COUNT,
                USER_COUNT + PRODUCT_COUNT + ORDER_COUNT + ORDER_ITEM_COUNT + TYPE_COVERAGE_COUNT,
                outputDirectory
        );
        writeManifest(manifestFile, summary);
        return summary;
    }

    private void writeUsers(Path file, Random random) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writeRow(writer,
                    "id", "username", "email", "password", "first_name", "last_name", "age",
                    "phone", "vip_level", "is_locked", "created_at", "updated_at", "remark"
            );
            for (int i = 1; i <= USER_COUNT; i++) {
                String firstName = pick(random, FIRST_NAME_PARTS);
                String lastName = pick(random, LAST_NAME_PARTS);
                String username = "user_" + i + "_" + randomToken(random, 6);
                String email = username + "@" + pick(random, DOMAINS);
                Integer age = random.nextInt(18, 71);
                String phone = "1" + (30 + random.nextInt(70)) + randomDigits(random, 9);
                String vipLevel = "V" + random.nextInt(0, 6);
                boolean locked = random.nextInt(100) < 7;
                LocalDateTime createdAt = randomDateTime(random, LocalDateTime.of(2022, 1, 1, 0, 0), LocalDateTime.of(2026, 4, 1, 23, 59));
                LocalDateTime updatedAt = createdAt.plusHours(random.nextInt(0, 24 * 120)).truncatedTo(ChronoUnit.SECONDS);
                String remark = buildRemark(random, "USER", i);
                writeRow(writer,
                        i,
                        username,
                        email,
                        "Pwd@" + randomToken(random, 10),
                        firstName,
                        lastName,
                        random.nextInt(100) < 4 ? null : age,
                        phone,
                        vipLevel,
                        locked,
                        createdAt,
                        updatedAt,
                        random.nextInt(100) < 10 ? null : remark
                );
            }
        }
    }

    private void writeProducts(Path file, Random random) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writeRow(writer,
                    "id", "name", "description", "price", "stock_quantity", "sku", "category",
                    "is_active", "rating", "weight_kg", "created_at", "updated_at"
            );
            for (int i = 1; i <= PRODUCT_COUNT; i++) {
                String name = pick(random, PRODUCT_ADJECTIVES) + pick(random, PRODUCT_NOUNS) + "-" + randomToken(random, 4);
                BigDecimal price = randomDecimal(random, 9_99, 199_999_99, 2);
                Integer stock = random.nextInt(0, 5_001);
                BigDecimal rating = randomDecimal(random, 10, 50, 1);
                BigDecimal weight = randomDecimal(random, 5, 2_500, 3);
                LocalDateTime createdAt = randomDateTime(random, LocalDateTime.of(2022, 6, 1, 0, 0), LocalDateTime.of(2026, 3, 31, 23, 59));
                LocalDateTime updatedAt = createdAt.plusMinutes(random.nextInt(0, 60 * 24 * 30)).truncatedTo(ChronoUnit.SECONDS);
                writeRow(writer,
                        i,
                        name,
                        buildLargeText(random, "PRODUCT", i),
                        price,
                        stock,
                        "SKU-" + i + "-" + randomToken(random, 5),
                        random.nextInt(100) < 8 ? null : pick(random, PRODUCT_CATEGORIES),
                        random.nextInt(100) >= 12,
                        rating,
                        weight,
                        createdAt,
                        updatedAt
                );
            }
        }
    }

    private void writeOrders(Path file, Random random) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writeRow(writer,
                    "id", "user_id", "order_number", "total_amount", "status", "order_date",
                    "shipping_address", "payment_method", "note"
            );
            for (int i = 1; i <= ORDER_COUNT; i++) {
                LocalDateTime orderDate = randomDateTime(random, LocalDateTime.of(2023, 1, 1, 0, 0), LocalDateTime.of(2026, 4, 10, 23, 59));
                writeRow(writer,
                        i,
                        random.nextInt(1, USER_COUNT + 1),
                        "ORD-" + orderDate.toLocalDate() + "-" + i + "-" + randomToken(random, 4),
                        randomDecimal(random, 100, 300_000_00, 2),
                        pick(random, ORDER_STATUSES),
                        orderDate,
                        buildAddress(random),
                        random.nextBoolean() ? "ALIPAY" : "CARD",
                        random.nextInt(100) < 18 ? null : buildRemark(random, "ORDER", i)
                );
            }
        }
    }

    private void writeOrderItems(Path file, Random random) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writeRow(writer,
                    "id", "order_id", "product_id", "quantity", "unit_price", "discount_amount", "total_price"
            );
            for (int i = 1; i <= ORDER_ITEM_COUNT; i++) {
                int quantity = random.nextInt(1, 11);
                BigDecimal unitPrice = randomDecimal(random, 5_99, 39_999_99, 2);
                BigDecimal discount = random.nextInt(100) < 35
                        ? randomDecimal(random, 0, unitPrice.movePointRight(2).intValue() / 3, 2)
                        : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
                BigDecimal totalPrice = unitPrice.multiply(BigDecimal.valueOf(quantity)).subtract(discount).setScale(2, RoundingMode.HALF_UP);
                writeRow(writer,
                        i,
                        random.nextInt(1, ORDER_COUNT + 1),
                        random.nextInt(1, PRODUCT_COUNT + 1),
                        quantity,
                        unitPrice,
                        discount,
                        totalPrice
                );
            }
        }
    }

    private void writeTypeCoverage(Path file, Random random) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writeRow(writer,
                    "id", "case_code", "primitive_byte", "small_number", "int_number", "long_number",
                    "float_number", "double_number", "precise_amount", "fixed_char", "short_text",
                    "unicode_text", "large_text", "primitive_flag", "wrapper_flag", "sql_date",
                    "sql_time", "sql_timestamp", "local_date", "local_time", "local_date_time",
                    "uuid_value", "status", "json_payload", "binary_base64", "nullable_text", "nullable_amount"
            );
            for (int i = 1; i <= TYPE_COVERAGE_COUNT; i++) {
                NumericBundle numericBundle = createNumericBundle(random, i);
                LocalDate date = randomDate(random, LocalDate.of(2000, 1, 1), LocalDate.of(2030, 12, 31));
                LocalTime time = LocalTime.of(random.nextInt(0, 24), random.nextInt(0, 60), random.nextInt(0, 60));
                LocalDateTime dateTime = LocalDateTime.of(date, time);
                String uuid = UUID.randomUUID().toString();
                byte[] binary = new byte[16 + random.nextInt(32)];
                random.nextBytes(binary);
                String binaryBase64 = Base64.getEncoder().encodeToString(binary);
                String shortText = "CASE-" + i + "-" + pick(random, SPECIAL_TOKENS);
                String unicodeText = "随机内容-" + pick(random, CITY_PARTS) + "-" + pick(random, SPECIAL_TOKENS) + "-" + randomToken(random, 5);
                String largeText = buildLargeText(random, "TYPE", i);
                String jsonPayload = "{\"caseCode\":\"TC-" + i + "\",\"active\":" + (i % 2 == 0) + ",\"tags\":[\"" + pick(random, PRODUCT_CATEGORIES) + "\",\"" + pick(random, ORDER_STATUSES) + "\"]}";
                writeRow(writer,
                        i,
                        "TC-" + i,
                        numericBundle.primitiveByte(),
                        numericBundle.smallNumber(),
                        numericBundle.intNumber(),
                        numericBundle.longNumber(),
                        numericBundle.floatNumber(),
                        numericBundle.doubleNumber(),
                        numericBundle.preciseAmount(),
                        randomChar(random),
                        shortText,
                        unicodeText,
                        largeText,
                        i % 2 == 0,
                        i % 9 == 0 ? null : i % 3 == 0,
                        date,
                        time,
                        dateTime,
                        date.plusDays(random.nextInt(0, 90)),
                        time.plusSeconds(random.nextInt(0, 600)),
                        dateTime.plusDays(random.nextInt(0, 45)).plusMinutes(random.nextInt(0, 180)),
                        uuid,
                        TYPE_STATUSES[i % TYPE_STATUSES.length],
                        jsonPayload,
                        binaryBase64,
                        i % 7 == 0 ? null : buildRemark(random, "TYPE", i),
                        i % 11 == 0 ? null : randomDecimal(random, 1, 999_999, 4)
                );
            }
        }
    }

    private NumericBundle createNumericBundle(Random random, int index) {
        return switch (index % 6) {
            case 0 -> new NumericBundle(
                    Byte.MIN_VALUE,
                    Short.MIN_VALUE,
                    Integer.MIN_VALUE + index,
                    Long.MIN_VALUE + index,
                    -Float.MAX_VALUE / 10,
                    -Double.MAX_VALUE / 10,
                    new BigDecimal("-99999999.9999")
            );
            case 1 -> new NumericBundle(
                    Byte.MAX_VALUE,
                    Short.MAX_VALUE,
                    Integer.MAX_VALUE - index,
                    Long.MAX_VALUE - index,
                    Float.MAX_VALUE / 10,
                    Double.MAX_VALUE / 10,
                    new BigDecimal("99999999.9999")
            );
            default -> new NumericBundle(
                    (byte) random.nextInt(Byte.MIN_VALUE, Byte.MAX_VALUE + 1),
                    (short) random.nextInt(Short.MIN_VALUE, Short.MAX_VALUE + 1),
                    random.nextInt(),
                    random.nextLong(),
                    BigDecimal.valueOf(random.nextDouble(-9_999_999D, 9_999_999D)).setScale(4, RoundingMode.HALF_UP).floatValue(),
                    BigDecimal.valueOf(random.nextDouble(-999_999_999D, 999_999_999D)).setScale(6, RoundingMode.HALF_UP).doubleValue(),
                    randomDecimal(random, -999_999_999, 999_999_999, 4)
            );
        };
    }

    private static void writeManifest(Path file, DatasetSummary summary) throws IOException {
        try (BufferedWriter writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
            writer.write("# 随机测试数据集说明");
            writer.newLine();
            writer.newLine();
            writer.write("- 生成种子: `" + summary.seed() + "`");
            writer.newLine();
            writer.write("- 总记录数: `" + summary.totalRecords() + "`");
            writer.newLine();
            writer.write("- 输出目录: `" + summary.outputDirectory() + "`");
            writer.newLine();
            writer.newLine();
            writer.write("## 文件列表");
            writer.newLine();
            writer.write("- `users.csv`: " + summary.userCount() + " 条");
            writer.newLine();
            writer.write("- `products.csv`: " + summary.productCount() + " 条");
            writer.newLine();
            writer.write("- `orders.csv`: " + summary.orderCount() + " 条");
            writer.newLine();
            writer.write("- `order_items.csv`: " + summary.orderItemCount() + " 条");
            writer.newLine();
            writer.write("- `type_coverage.csv`: " + summary.typeCoverageCount() + " 条");
            writer.newLine();
            writer.newLine();
            writer.write("## 说明");
            writer.newLine();
            writer.write("- 所有文件均为 UTF-8 编码 CSV，首行为表头。");
            writer.newLine();
            writer.write("- `type_coverage.csv` 额外覆盖数值、布尔、日期时间、UUID、枚举、长文本、二进制 Base64、JSON 字符串和空值场景。");
            writer.newLine();
            writer.write("- `orders.csv` 与 `order_items.csv` 使用显式外键 ID，便于导入数据库或做性能压测。");
            writer.newLine();
        }
    }

    private static void recreateDirectory(Path directory) throws IOException {
        if (Files.exists(directory)) {
            try (var paths = Files.walk(directory)) {
                paths.sorted(Comparator.reverseOrder())
                        .forEach(path -> {
                            try {
                                Files.delete(path);
                            } catch (IOException ex) {
                                throw new IllegalStateException("删除旧数据目录失败: " + path, ex);
                            }
                        });
            }
        }
        Files.createDirectories(directory);
    }

    private static String buildAddress(Random random) {
        return pick(random, CITY_PARTS) + "市" + pick(random, STREET_PARTS) + random.nextInt(1, 999) + "号 "
                + "SOHO-" + random.nextInt(1, 50) + "-" + random.nextInt(101, 3008);
    }

    private static String buildRemark(Random random, String prefix, int index) {
        return prefix + "-" + index + "-" + pick(random, SPECIAL_TOKENS) + "-" + pick(random, CITY_PARTS);
    }

    private static String buildLargeText(Random random, String prefix, int index) {
        String unit = prefix + "-" + index + "-" + pick(random, SPECIAL_TOKENS) + "-" + randomToken(random, 8);
        return (unit + "|").repeat(8 + random.nextInt(8));
    }

    private static char randomChar(Random random) {
        char[] candidates = {'A', 'B', 'C', '中', '文', '#', '@', '9'};
        return candidates[random.nextInt(candidates.length)];
    }

    private static LocalDateTime randomDateTime(Random random, LocalDateTime start, LocalDateTime end) {
        long seconds = ChronoUnit.SECONDS.between(start, end);
        return start.plusSeconds(random.nextLong(seconds + 1)).truncatedTo(ChronoUnit.SECONDS);
    }

    private static LocalDate randomDate(Random random, LocalDate start, LocalDate end) {
        long days = ChronoUnit.DAYS.between(start, end);
        return start.plusDays(random.nextLong(days + 1));
    }

    private static String randomToken(Random random, int length) {
        String alphabet = "abcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(alphabet.charAt(random.nextInt(alphabet.length())));
        }
        return builder.toString();
    }

    private static String randomDigits(Random random, int length) {
        StringBuilder builder = new StringBuilder(length);
        for (int i = 0; i < length; i++) {
            builder.append(random.nextInt(10));
        }
        return builder.toString();
    }

    private static BigDecimal randomDecimal(Random random, int minScaledValue, int maxScaledValue, int scale) {
        int value = random.nextInt(minScaledValue, maxScaledValue + 1);
        return BigDecimal.valueOf(value, scale).setScale(scale, RoundingMode.HALF_UP);
    }

    private static <T> T pick(Random random, T[] values) {
        return values[random.nextInt(values.length)];
    }

    private static void writeRow(BufferedWriter writer, Object... values) throws IOException {
        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                writer.write(',');
            }
            writer.write('"');
            writer.write(escapeCsv(values[i]));
            writer.write('"');
        }
        writer.newLine();
    }

    private static String escapeCsv(Object value) {
        if (value == null) {
            return "";
        }
        return value.toString().replace("\"", "\"\"");
    }

    public record DatasetSummary(
            long seed,
            int userCount,
            int productCount,
            int orderCount,
            int orderItemCount,
            int typeCoverageCount,
            int totalRecords,
            Path outputDirectory
    ) {
    }

    private record NumericBundle(
            byte primitiveByte,
            short smallNumber,
            int intNumber,
            long longNumber,
            float floatNumber,
            double doubleNumber,
            BigDecimal preciseAmount
    ) {
    }
}
