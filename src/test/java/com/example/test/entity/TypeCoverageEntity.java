package com.example.test.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.sql.Date;
import java.sql.Time;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.UUID;

@Entity
@Table(name = "type_coverage_cases")
public class TypeCoverageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "primitive_byte", nullable = false)
    private byte primitiveByte;

    @Column(name = "small_number", nullable = false)
    private short smallNumber;

    @Column(name = "int_number", nullable = false)
    private int intNumber;

    @Column(name = "long_number", nullable = false)
    private long longNumber;

    @Column(name = "float_number", nullable = false)
    private float floatNumber;

    @Column(name = "double_number", nullable = false)
    private double doubleNumber;

    @Column(name = "precise_amount", nullable = false, precision = 18, scale = 4)
    private BigDecimal preciseAmount;

    @Column(name = "fixed_char", nullable = false, length = 1)
    private char fixedChar;

    @Column(name = "short_text", nullable = false, length = 64)
    private String shortText;

    @Column(name = "unicode_text", length = 4000)
    private String unicodeText;

    @Lob
    @Column(name = "large_text")
    private String largeText;

    @Column(name = "primitive_flag", nullable = false)
    private boolean primitiveFlag;

    @Column(name = "wrapper_flag")
    private Boolean wrapperFlag;

    @Column(name = "sql_date")
    private Date sqlDate;

    @Column(name = "sql_time", columnDefinition = "time(3)")
    private Time sqlTime;

    @Column(name = "sql_timestamp")
    private Timestamp sqlTimestamp;

    @Column(name = "local_date")
    private LocalDate localDate;

    @Column(name = "local_time", columnDefinition = "time(3)")
    private LocalTime localTime;

    @Column(name = "local_datetime")
    private LocalDateTime localDateTime;

    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "uuid_value", length = 36)
    private UUID uuidValue;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", length = 16, columnDefinition = "VARCHAR(16)")
    private TypeStatus status;

    @Column(name = "binary_data", length = 512)
    private byte[] binaryData;

    @Column(name = "nullable_text", length = 128)
    private String nullableText;

    @Column(name = "nullable_amount", precision = 10, scale = 2)
    private BigDecimal nullableAmount;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public byte getPrimitiveByte() {
        return primitiveByte;
    }

    public void setPrimitiveByte(byte primitiveByte) {
        this.primitiveByte = primitiveByte;
    }

    public short getSmallNumber() {
        return smallNumber;
    }

    public void setSmallNumber(short smallNumber) {
        this.smallNumber = smallNumber;
    }

    public int getIntNumber() {
        return intNumber;
    }

    public void setIntNumber(int intNumber) {
        this.intNumber = intNumber;
    }

    public long getLongNumber() {
        return longNumber;
    }

    public void setLongNumber(long longNumber) {
        this.longNumber = longNumber;
    }

    public float getFloatNumber() {
        return floatNumber;
    }

    public void setFloatNumber(float floatNumber) {
        this.floatNumber = floatNumber;
    }

    public double getDoubleNumber() {
        return doubleNumber;
    }

    public void setDoubleNumber(double doubleNumber) {
        this.doubleNumber = doubleNumber;
    }

    public BigDecimal getPreciseAmount() {
        return preciseAmount;
    }

    public void setPreciseAmount(BigDecimal preciseAmount) {
        this.preciseAmount = preciseAmount;
    }

    public char getFixedChar() {
        return fixedChar;
    }

    public void setFixedChar(char fixedChar) {
        this.fixedChar = fixedChar;
    }

    public String getShortText() {
        return shortText;
    }

    public void setShortText(String shortText) {
        this.shortText = shortText;
    }

    public String getUnicodeText() {
        return unicodeText;
    }

    public void setUnicodeText(String unicodeText) {
        this.unicodeText = unicodeText;
    }

    public String getLargeText() {
        return largeText;
    }

    public void setLargeText(String largeText) {
        this.largeText = largeText;
    }

    public boolean isPrimitiveFlag() {
        return primitiveFlag;
    }

    public void setPrimitiveFlag(boolean primitiveFlag) {
        this.primitiveFlag = primitiveFlag;
    }

    public Boolean getWrapperFlag() {
        return wrapperFlag;
    }

    public void setWrapperFlag(Boolean wrapperFlag) {
        this.wrapperFlag = wrapperFlag;
    }

    public Date getSqlDate() {
        return sqlDate;
    }

    public void setSqlDate(Date sqlDate) {
        this.sqlDate = sqlDate;
    }

    public Time getSqlTime() {
        return sqlTime;
    }

    public void setSqlTime(Time sqlTime) {
        this.sqlTime = sqlTime;
    }

    public Timestamp getSqlTimestamp() {
        return sqlTimestamp;
    }

    public void setSqlTimestamp(Timestamp sqlTimestamp) {
        this.sqlTimestamp = sqlTimestamp;
    }

    public LocalDate getLocalDate() {
        return localDate;
    }

    public void setLocalDate(LocalDate localDate) {
        this.localDate = localDate;
    }

    public LocalTime getLocalTime() {
        return localTime;
    }

    public void setLocalTime(LocalTime localTime) {
        this.localTime = localTime;
    }

    public LocalDateTime getLocalDateTime() {
        return localDateTime;
    }

    public void setLocalDateTime(LocalDateTime localDateTime) {
        this.localDateTime = localDateTime;
    }

    public UUID getUuidValue() {
        return uuidValue;
    }

    public void setUuidValue(UUID uuidValue) {
        this.uuidValue = uuidValue;
    }

    public TypeStatus getStatus() {
        return status;
    }

    public void setStatus(TypeStatus status) {
        this.status = status;
    }

    public byte[] getBinaryData() {
        return binaryData;
    }

    public void setBinaryData(byte[] binaryData) {
        this.binaryData = binaryData;
    }

    public String getNullableText() {
        return nullableText;
    }

    public void setNullableText(String nullableText) {
        this.nullableText = nullableText;
    }

    public BigDecimal getNullableAmount() {
        return nullableAmount;
    }

    public void setNullableAmount(BigDecimal nullableAmount) {
        this.nullableAmount = nullableAmount;
    }
}
