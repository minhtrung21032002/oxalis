package com.example.oxalis.entity;

import com.example.oxalis.enumeration.TransmissionStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

import java.time.Instant;

@Entity
@Table(name = "peppol_transmission")
@Data
public class PeppolTransmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "transmission_id", unique = true)
    private String transmissionId;

    private String senderId;
    private String receiverId;

    private String documentType;
    private String processId;

    private String transportProtocol;

    @Enumerated(EnumType.STRING)
    private TransmissionStatus status;

    private Instant createdAt;

    private String errorCode;

    @Column(length = 2000)
    private String errorMessage;

}
