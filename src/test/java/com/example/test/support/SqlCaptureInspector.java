package com.example.test.support;

import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.concurrent.CopyOnWriteArrayList;

public class SqlCaptureInspector implements StatementInspector {

    private final List<String> sqlStatements = new CopyOnWriteArrayList<>();

    @Override
    public String inspect(String sql) {
        sqlStatements.add(sql);
        return sql;
    }

    public void clear() {
        sqlStatements.clear();
    }

    public List<String> snapshot() {
        return new ArrayList<>(sqlStatements);
    }

    public String findLastSqlContaining(String keyword) {
        String loweredKeyword = keyword.toLowerCase(Locale.ROOT);
        List<String> snapshot = snapshot();
        for (int i = snapshot.size() - 1; i >= 0; i--) {
            String sql = snapshot.get(i);
            if (sql.toLowerCase(Locale.ROOT).contains(loweredKeyword)) {
                return sql;
            }
        }
        return null;
    }
}
