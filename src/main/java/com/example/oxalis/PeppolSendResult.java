package com.example.oxalis;

import lombok.Data;

import java.time.Instant;

@Data
public class PeppolSendResult {

    private String transmissionId;
    private Instant timestamp;

    private String sender;
    private String receiver;

    private String documentType;
    private String processId;

    private String transportProtocol;
    private String receiptType;

    private boolean acceptedByAp;
}
