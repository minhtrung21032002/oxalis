package com.example.oxalis.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "peppol_payload")
@Data
public class PeppolPayload {

    @Id
    private String transmissionId;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String xml;

    private String checksum; // optional (SHA-256)

    private Instant createdAt;
}
