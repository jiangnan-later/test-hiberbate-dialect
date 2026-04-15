package com.example.test.support;

import org.hibernate.SessionFactory;
import org.hibernate.boot.Metadata;
import org.hibernate.boot.MetadataSources;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.resource.jdbc.spi.StatementInspector;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SessionFactoryBuilderSupport {

    private SessionFactoryBuilderSupport() {
    }

    public static StandardServiceRegistry buildRegistry(
            StatementInspector statementInspector,
            Map<String, Object> overrides
    ) {
        StandardServiceRegistryBuilder builder = new StandardServiceRegistryBuilder()
                .configure()
                .applySetting("hibernate.show_sql", "false")
                .applySetting("hibernate.format_sql", "true")
                .applySetting("hibernate.hbm2ddl.halt_on_error", "true")
                .applySetting("hibernate.hbm2ddl.auto", "create-drop");

        if (statementInspector != null) {
            builder.applySetting("hibernate.session_factory.statement_inspector", statementInspector);
        }

        if (overrides != null) {
            for (Map.Entry<String, Object> entry : overrides.entrySet()) {
                builder.applySetting(entry.getKey(), entry.getValue());
            }
        }

        return builder.build();
    }

    public static Metadata buildMetadata(
            StandardServiceRegistry registry,
            Class<?>... annotatedClasses
    ) {
        MetadataSources metadataSources = new MetadataSources(registry);
        for (Class<?> annotatedClass : annotatedClasses) {
            metadataSources.addAnnotatedClass(annotatedClass);
        }
        return metadataSources.getMetadataBuilder().build();
    }

    public static SessionFactory buildSessionFactory(
            StatementInspector statementInspector,
            Map<String, Object> overrides,
            Class<?>... annotatedClasses
    ) {
        StandardServiceRegistry registry = buildRegistry(statementInspector, overrides);
        try {
            return buildMetadata(registry, annotatedClasses).getSessionFactoryBuilder().build();
        } catch (RuntimeException ex) {
            StandardServiceRegistryBuilder.destroy(registry);
            throw ex;
        }
    }

    public static Map<String, Object> createSettings(String dialectClassName) {
        Map<String, Object> settings = new LinkedHashMap<>();
        settings.put("hibernate.dialect", dialectClassName);
        return settings;
    }
}
