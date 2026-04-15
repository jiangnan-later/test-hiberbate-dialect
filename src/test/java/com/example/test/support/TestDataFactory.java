package com.example.test.support;

import com.example.test.entity.TypeCoverageEntity;
import com.example.test.entity.TypeStatus;
import com.example.test.entity.User;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

public final class TestDataFactory {

    private TestDataFactory() {
    }

    public static User createUser(String prefix, int index) {
        User user = new User(
                prefix + index,
                prefix + index + "@example.com",
                "password123"
        );
        user.setFirstName("User");
        user.setLastName(String.valueOf(index));
        user.setAge(20 + index);
        return user;
    }

    public static TypeCoverageEntity createTypeCoverageEntity(String suffix) {
        TypeCoverageEntity entity = new TypeCoverageEntity();
        entity.setPrimitiveByte((byte) 12);
        entity.setSmallNumber((short) 32000);
        entity.setIntNumber(123456789);
        entity.setLongNumber(9876543210L);
        entity.setFloatNumber(12.5F);
        entity.setDoubleNumber(34.5678D);
        entity.setPreciseAmount(new BigDecimal("123456.7890"));
        entity.setFixedChar('A');
        entity.setShortText("类型覆盖-" + suffix);
        entity.setUnicodeText("中英混合内容-" + suffix + "-special_'\"_%");
        entity.setLargeText("LONG_TEXT_" + suffix.repeat(16));
        entity.setPrimitiveFlag(true);
        entity.setWrapperFlag(Boolean.FALSE);
        entity.setSqlDate(Date.valueOf(LocalDate.of(2024, 2, 29)));
        entity.setSqlTime(Time.valueOf(LocalTime.of(23, 59, 58)));
        entity.setSqlTimestamp(Timestamp.valueOf(LocalDateTime.of(2024, 2, 29, 23, 59, 58)));
        entity.setLocalDate(LocalDate.of(2025, 1, 15));
        entity.setLocalTime(LocalTime.of(8, 30, 15));
        entity.setLocalDateTime(LocalDateTime.of(2025, 1, 15, 8, 30, 15));
        entity.setUuidValue(UUID.randomUUID());
        entity.setStatus(TypeStatus.ACTIVE);
        entity.setBinaryData(("BIN_" + suffix).getBytes(StandardCharsets.UTF_8));
        entity.setNullableText(null);
        entity.setNullableAmount(null);
        return entity;
    }
}
