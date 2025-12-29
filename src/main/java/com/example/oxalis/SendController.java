package com.example.oxalis;

import com.example.oxalis.exception.PeppolContentException;
import com.example.oxalis.exception.PeppolTransportException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;


@RestController
@RequiredArgsConstructor
@RequestMapping("/send")
public class SendController {

    private final PeppolTransmissionService peppolTransmissionService;

    @PostMapping(consumes = "application/xml", produces = "application/json")
    public ResponseEntity<PeppolSendResult> send(@RequestBody String xml) {

        try (InputStream payload = new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8))) {

            PeppolSendResult result = peppolTransmissionService.send(payload);

            return ResponseEntity.ok(result);

        } catch (PeppolContentException e) {
            e.printStackTrace();
            return ResponseEntity.badRequest().build();

        } catch (PeppolTransportException e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.BAD_GATEWAY).build();

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.internalServerError().build();
        }
    }

}
