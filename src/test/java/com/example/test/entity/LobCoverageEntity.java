package com.example.test.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;

import java.sql.Blob;
import java.sql.Clob;

@Entity
@Table(name = "lob_coverage_cases")
public class LobCoverageEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Lob
    @Column(name = "binary_payload", columnDefinition = "BLOB")
    private byte[] binaryPayload;

    @Lob
    @Column(name = "blob_payload", columnDefinition = "BLOB")
    private Blob blobPayload;

    @Lob
    @Column(name = "clob_payload", columnDefinition = "CLOB")
    private Clob clobPayload;

    @Lob
    @Column(name = "long_text_payload", columnDefinition = "CLOB")
    private String longTextPayload;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public byte[] getBinaryPayload() {
        return binaryPayload;
    }

    public void setBinaryPayload(byte[] binaryPayload) {
        this.binaryPayload = binaryPayload;
    }

    public Blob getBlobPayload() {
        return blobPayload;
    }

    public void setBlobPayload(Blob blobPayload) {
        this.blobPayload = blobPayload;
    }

    public Clob getClobPayload() {
        return clobPayload;
    }

    public void setClobPayload(Clob clobPayload) {
        this.clobPayload = clobPayload;
    }

    public String getLongTextPayload() {
        return longTextPayload;
    }

    public void setLongTextPayload(String longTextPayload) {
        this.longTextPayload = longTextPayload;
    }
}
