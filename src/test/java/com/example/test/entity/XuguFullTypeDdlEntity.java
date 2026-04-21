package com.example.test.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;

@Entity
@Table(name = "xugu_full_type_ddl_cases")
public class XuguFullTypeDdlEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "bool_value", columnDefinition = "BOOLEAN")
    private Boolean boolValue;

    @Column(name = "tinyint_value", columnDefinition = "TINYINT")
    private Byte tinyintValue;

    @Column(name = "smallint_value", columnDefinition = "SMALLINT")
    private Short smallintValue;

    @Column(name = "integer_value", columnDefinition = "INTEGER")
    private Integer integerValue;

    @Column(name = "bigint_value", columnDefinition = "BIGINT")
    private Long bigintValue;

    @Column(name = "numeric_value", columnDefinition = "NUMERIC(18,4)")
    private BigDecimal numericValue;

    @Column(name = "float_value", columnDefinition = "FLOAT")
    private Float floatValue;

    @Column(name = "double_value", columnDefinition = "DOUBLE")
    private Double doubleValue;

    @Column(name = "date_value", columnDefinition = "DATE")
    private String dateValue;

    @Column(name = "time_value", columnDefinition = "TIME")
    private String timeValue;

    @Column(name = "time_tz_value", columnDefinition = "TIME WITH TIME ZONE")
    private String timeWithTimeZoneValue;

    @Column(name = "datetime_value", columnDefinition = "DATETIME")
    private String datetimeValue;

    @Column(name = "datetime_tz_value", columnDefinition = "DATETIME WITH TIME ZONE")
    private String datetimeWithTimeZoneValue;

    @Column(name = "interval_year_value", columnDefinition = "INTERVAL YEAR")
    private String intervalYearValue;

    @Column(name = "interval_year_month_value", columnDefinition = "INTERVAL YEAR TO MONTH")
    private String intervalYearToMonthValue;

    @Column(name = "interval_month_value", columnDefinition = "INTERVAL MONTH")
    private String intervalMonthValue;

    @Column(name = "interval_day_value", columnDefinition = "INTERVAL DAY")
    private String intervalDayValue;

    @Column(name = "interval_day_hour_value", columnDefinition = "INTERVAL DAY TO HOUR")
    private String intervalDayToHourValue;

    @Column(name = "interval_hour_value", columnDefinition = "INTERVAL HOUR")
    private String intervalHourValue;

    @Column(name = "interval_day_minute_value", columnDefinition = "INTERVAL DAY TO MINUTE")
    private String intervalDayToMinuteValue;

    @Column(name = "interval_hour_minute_value", columnDefinition = "INTERVAL HOUR TO MINUTE")
    private String intervalHourToMinuteValue;

    @Column(name = "interval_minute_value", columnDefinition = "INTERVAL MINUTE")
    private String intervalMinuteValue;

    @Column(name = "interval_day_second_value", columnDefinition = "INTERVAL DAY TO SECOND")
    private String intervalDayToSecondValue;

    @Column(name = "interval_hour_second_value", columnDefinition = "INTERVAL HOUR TO SECOND")
    private String intervalHourToSecondValue;

    @Column(name = "interval_minute_second_value", columnDefinition = "INTERVAL MINUTE TO SECOND")
    private String intervalMinuteToSecondValue;

    @Column(name = "interval_second_value", columnDefinition = "INTERVAL SECOND")
    private String intervalSecondValue;

    @Column(name = "rowversion_value", columnDefinition = "ROWVERSION")
    private byte[] rowversionValue;

    @Column(name = "guid_value", columnDefinition = "GUID")
    private String guidValue;

    @Column(name = "char_value", columnDefinition = "CHAR(8)")
    private String charValue;

    @Column(name = "clob_value", columnDefinition = "CLOB")
    private String clobValue;

    @Column(name = "binary_value", columnDefinition = "BINARY(32)")
    private byte[] binaryValue;

    @Column(name = "blob_value", columnDefinition = "BLOB")
    private byte[] blobValue;

    @Column(name = "rowid_value", columnDefinition = "ROWID")
    private String rowidValue;

    @Column(name = "json_payload", columnDefinition = "JSON")
    private String jsonPayload;

    @Column(name = "point_value", columnDefinition = "POINT")
    private String pointValue;

    @Column(name = "lseg_value", columnDefinition = "LSEG")
    private String lsegValue;

    @Column(name = "line_value", columnDefinition = "LINE")
    private String lineValue;

    @Column(name = "box_value", columnDefinition = "BOX")
    private String boxValue;

    @Column(name = "path_value", columnDefinition = "PATH")
    private String pathValue;

    @Column(name = "polygon_value", columnDefinition = "POLYGON")
    private String polygonValue;

    @Column(name = "circle_value", columnDefinition = "CIRCLE")
    private String circleValue;

    @Column(name = "bit_value", columnDefinition = "BIT(8)")
    private String bitValue;

    @Column(name = "varbit_value", columnDefinition = "VARBIT(32)")
    private String varbitValue;

    @Column(name = "xml_payload", columnDefinition = "XML")
    private String xmlPayload;
}
