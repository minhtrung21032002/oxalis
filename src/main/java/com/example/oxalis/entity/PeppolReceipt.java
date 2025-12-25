package com.example.oxalis.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "peppol_receipt")
@Data
public class PeppolReceipt {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String transmissionId;

    private String receiptType;

    @Lob
    @Column(columnDefinition = "CLOB")
    private String receiptXml;

    private Instant receivedAt;
}
