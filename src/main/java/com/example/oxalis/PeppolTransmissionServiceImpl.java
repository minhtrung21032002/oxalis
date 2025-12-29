package com.example.oxalis;

import com.example.oxalis.exception.PeppolContentException;
import com.example.oxalis.exception.PeppolTransportException;
import lombok.RequiredArgsConstructor;
import network.oxalis.ng.api.lang.OxalisContentException;
import network.oxalis.ng.api.lang.OxalisTransmissionException;
import network.oxalis.ng.api.outbound.TransmissionResponse;
import network.oxalis.ng.api.outbound.TransmissionService;
import network.oxalis.vefa.peppol.common.lang.PeppolException;
import network.oxalis.vefa.peppol.common.model.Header;
import network.oxalis.vefa.peppol.common.model.Receipt;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;

@Service
@RequiredArgsConstructor
public class PeppolTransmissionServiceImpl implements PeppolTransmissionService {

    private final TransmissionService transmissionService;

    @Override
    public PeppolSendResult send(InputStream payload) throws PeppolException {

        try {
            TransmissionResponse response = transmissionService.send(payload);

            return mapResult(response);

        } catch (OxalisContentException e) {
            throw new PeppolContentException("Invalid PEPPOL document", e);

        } catch (OxalisTransmissionException e) {
            throw new PeppolTransportException("PEPPOL transmission failed", e);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private PeppolSendResult mapResult(
            TransmissionResponse response) {

        PeppolSendResult result = new PeppolSendResult();

        result.setTransmissionId(
                response.getTransmissionIdentifier().toString());

        result.setTimestamp(
                response.getTimestamp().toInstant());

        Header header = response.getHeader();

        if (header != null) {
            result.setSender(
                    header.getSender().getIdentifier());
            result.setReceiver(
                    header.getReceiver().getIdentifier());
            result.setDocumentType(
                    header.getDocumentType().getIdentifier());
            result.setProcessId(
                    header.getProcess().getIdentifier());
        }

        result.setTransportProtocol(
                response.getTransportProtocol().getIdentifier());

        Receipt receipt = response.primaryReceipt();
        if (receipt != null) {
            result.setReceiptType(receipt.getType());
            result.setAcceptedByAp(true);
        } else {
            result.setAcceptedByAp(false);
        }

        return result;
    }



}
