package com.example.oxalis;

import com.example.oxalis.entity.PeppolPayload;
import com.example.oxalis.entity.PeppolReceipt;
import com.example.oxalis.entity.PeppolTransmission;
import com.example.oxalis.enumeration.TransmissionStatus;
import com.example.oxalis.exception.PeppolContentException;
import com.example.oxalis.exception.PeppolTransportException;
import com.example.oxalis.repository.PeppolPayloadRepository;
import com.example.oxalis.repository.PeppolReceiptRepository;
import com.example.oxalis.repository.PeppolTransmissionRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import network.oxalis.ng.api.lang.OxalisContentException;
import network.oxalis.ng.api.lang.OxalisTransmissionException;
import network.oxalis.ng.api.outbound.TransmissionResponse;
import network.oxalis.ng.api.outbound.TransmissionService;
import network.oxalis.vefa.peppol.common.lang.PeppolException;
import network.oxalis.vefa.peppol.common.model.Header;
import network.oxalis.vefa.peppol.common.model.Receipt;
import org.springframework.stereotype.Service;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.Instant;

@Service
@RequiredArgsConstructor
public class PeppolTransmissionServiceImpl implements PeppolTransmissionService {

    private final TransmissionService transmissionService;
    private final PeppolPayloadRepository payloadRepository;
    private final PeppolTransmissionRepository transmissionRepository;
    private final PeppolReceiptRepository receiptRepository;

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


    @Transactional
    public PeppolSendResult sendAndPersist(
            InputStream payloadStream,
            String originalXml) throws IOException, OxalisContentException, OxalisTransmissionException {

        PeppolPayload payload = new PeppolPayload();
        payload.setXml(originalXml);
        payload.setCreatedAt(Instant.now());

        payloadRepository.save(payload);

        try {
            TransmissionResponse response =
                    transmissionService.send(
                            new ByteArrayInputStream(
                                    originalXml.getBytes(StandardCharsets.UTF_8)));

            PeppolSendResult result = mapResult(response);

            payload.setTransmissionId(result.getTransmissionId());
            payloadRepository.save(payload);

            PeppolTransmission tx = new PeppolTransmission();
            tx.setTransmissionId(result.getTransmissionId());
            tx.setSenderId(result.getSender());
            tx.setReceiverId(result.getReceiver());
            tx.setDocumentType(result.getDocumentType());
            tx.setProcessId(result.getProcessId());
            tx.setTransportProtocol(result.getTransportProtocol());
            tx.setStatus(TransmissionStatus.SENT);
            tx.setCreatedAt(result.getTimestamp());

            transmissionRepository.save(tx);

            persistReceipt(response, result.getTransmissionId());

            return result;

        } catch (Exception e) {

            PeppolTransmission tx = new PeppolTransmission();
            tx.setStatus(TransmissionStatus.FAILED);
            tx.setErrorCode("SEND_ERROR");
            tx.setErrorMessage(e.getMessage());
            tx.setCreatedAt(Instant.now());

            transmissionRepository.save(tx);

            throw e;
        }
    }

    private void persistReceipt(
            TransmissionResponse response,
            String transmissionId) {

        Receipt receipt = response.primaryReceipt();
        if (receipt == null) {
            return;
        }

        PeppolReceipt entity = new PeppolReceipt();
        entity.setTransmissionId(transmissionId);
        entity.setReceiptType(receipt.getType());
        entity.setReceiptXml(new String(receipt.getValue(), StandardCharsets.UTF_8));
        entity.setReceivedAt(Instant.now());

        receiptRepository.save(entity);
    }

}
