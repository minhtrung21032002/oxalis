package com.example.oxalis;

import network.oxalis.vefa.peppol.common.lang.PeppolException;

import java.io.InputStream;

public interface PeppolTransmissionService {
    PeppolSendResult send(InputStream payload) throws PeppolException;
}
