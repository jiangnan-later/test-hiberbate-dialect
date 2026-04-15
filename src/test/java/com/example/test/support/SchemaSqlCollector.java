package com.example.test.support;

import org.hibernate.boot.Metadata;
import org.hibernate.boot.registry.StandardServiceRegistry;
import org.hibernate.boot.registry.StandardServiceRegistryBuilder;
import org.hibernate.tool.schema.internal.SchemaCreatorImpl;

import java.util.List;
import java.util.Map;

public final class SchemaSqlCollector {

    private SchemaSqlCollector() {
    }

    public static List<String> collectCreateCommands(
            Map<String, Object> overrides,
            Class<?>... annotatedClasses
    ) {
        StandardServiceRegistry registry = SessionFactoryBuilderSupport.buildRegistry(null, overrides);
        try {
            Metadata metadata = SessionFactoryBuilderSupport.buildMetadata(registry, annotatedClasses);
            return new SchemaCreatorImpl(registry).generateCreationCommands(metadata, false);
        } finally {
            StandardServiceRegistryBuilder.destroy(registry);
        }
    }
}
