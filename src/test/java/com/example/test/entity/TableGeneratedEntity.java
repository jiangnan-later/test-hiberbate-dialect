package com.example.test.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.TableGenerator;

@Entity
@Table(name = "table_generated_cases")
@TableGenerator(
        name = "xugu_table_case",
        table = "xugu_table_generator",
        pkColumnName = "generator_name",
        valueColumnName = "generator_value",
        pkColumnValue = "table_generated_cases",
        allocationSize = 1
)
public class TableGeneratedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.TABLE, generator = "xugu_table_case")
    private Long id;

    private String name;

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
