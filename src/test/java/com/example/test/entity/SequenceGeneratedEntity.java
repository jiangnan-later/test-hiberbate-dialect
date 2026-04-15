package com.example.test.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.SequenceGenerator;
import jakarta.persistence.Table;

@Entity
@Table(name = "sequence_generated_cases")
@SequenceGenerator(name = "xugu_seq_case", sequenceName = "xugu_seq_case_seq", allocationSize = 1)
public class SequenceGeneratedEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "xugu_seq_case")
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
