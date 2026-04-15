package com.example.test.ddl;

import com.example.test.entity.IdentityGeneratedEntity;
import com.example.test.entity.LobCoverageEntity;
import com.example.test.entity.ReservedKeywordEntity;
import com.example.test.entity.SequenceGeneratedEntity;
import com.example.test.entity.TableGeneratedEntity;
import com.example.test.entity.TypeCoverageEntity;
import com.example.test.support.SchemaSqlCollector;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Locale;

import static org.junit.jupiter.api.Assertions.assertTrue;

class DdlSqlGenerationUnitTest {

    @Test
    @DisplayName("建表 SQL 应覆盖主要字段类型与主键策略")
    void shouldGenerateExpectedDdlFragments() {
        List<String> commands = SchemaSqlCollector.collectCreateCommands(
                null,
                TypeCoverageEntity.class,
                LobCoverageEntity.class,
                IdentityGeneratedEntity.class,
                SequenceGeneratedEntity.class,
                TableGeneratedEntity.class,
                ReservedKeywordEntity.class
        );

        String ddl = String.join("\n", commands).toLowerCase(Locale.ROOT);
        assertTrue(ddl.contains("create table type_coverage_cases"));
        assertTrue(ddl.contains("create table lob_coverage_cases"));
        assertTrue(ddl.contains("numeric(18,4)") || ddl.contains("decimal(18,4)"));
        assertTrue(ddl.contains("varchar(64)"));
        assertTrue(ddl.contains("blob") || ddl.contains("binary"));
        assertTrue(ddl.contains("clob"));
        assertTrue(ddl.contains("create sequence") || ddl.contains("sequence"));
        assertTrue(ddl.contains("xugu_table_generator"));
    }

    @Test
    @DisplayName("保留字表名与列名应以方言转义符输出")
    void shouldQuoteReservedKeywords() {
        List<String> commands = SchemaSqlCollector.collectCreateCommands(
                null,
                ReservedKeywordEntity.class
        );

        String ddl = String.join("\n", commands).toLowerCase(Locale.ROOT);

        assertTrue(ddl.contains("`order`"));
        assertTrue(ddl.contains("`group`"));
        assertTrue(ddl.contains("`value`"));
    }
}
