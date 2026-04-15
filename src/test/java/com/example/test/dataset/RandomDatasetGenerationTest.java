package com.example.test.dataset;

import com.example.test.support.RandomDatasetGenerator;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RandomDatasetGenerationTest {

    @Test
    void should_generate_large_random_dataset_for_testing() throws IOException {
        Path outputDirectory = Path.of("target", "generated-test-data", "random-dataset");
        RandomDatasetGenerator generator = new RandomDatasetGenerator();

        RandomDatasetGenerator.DatasetSummary summary = generator.generate(outputDirectory);

        assertTrue(summary.totalRecords() >= 10_000, "总数据量必须不少于 1 万条");
        assertEquals(RandomDatasetGenerator.USER_COUNT, countDataRows(outputDirectory.resolve("users.csv")));
        assertEquals(RandomDatasetGenerator.PRODUCT_COUNT, countDataRows(outputDirectory.resolve("products.csv")));
        assertEquals(RandomDatasetGenerator.ORDER_COUNT, countDataRows(outputDirectory.resolve("orders.csv")));
        assertEquals(RandomDatasetGenerator.ORDER_ITEM_COUNT, countDataRows(outputDirectory.resolve("order_items.csv")));
        assertEquals(RandomDatasetGenerator.TYPE_COVERAGE_COUNT, countDataRows(outputDirectory.resolve("type_coverage.csv")));

        assertHeaderContains(outputDirectory.resolve("users.csv"), "username", "vip_level", "remark");
        assertHeaderContains(outputDirectory.resolve("products.csv"), "price", "weight_kg", "is_active");
        assertHeaderContains(outputDirectory.resolve("orders.csv"), "order_number", "shipping_address", "payment_method");
        assertHeaderContains(outputDirectory.resolve("type_coverage.csv"), "uuid_value", "json_payload", "binary_base64", "nullable_amount");
        assertTrue(Files.exists(outputDirectory.resolve("dataset-manifest.md")));
    }

    private static long countDataRows(Path file) throws IOException {
        try (var lines = Files.lines(file, StandardCharsets.UTF_8)) {
            return lines.skip(1).count();
        }
    }

    private static void assertHeaderContains(Path file, String... requiredColumns) throws IOException {
        List<String> lines = Files.readAllLines(file, StandardCharsets.UTF_8);
        String header = lines.get(0);
        for (String requiredColumn : requiredColumns) {
            assertTrue(header.contains('"' + requiredColumn + '"'), "缺少列: " + requiredColumn + " in " + file);
        }
    }
}
