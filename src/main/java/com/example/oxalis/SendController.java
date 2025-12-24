package com.example.oxalis;

import java.io.IOException;
import network.oxalis.ng.api.lang.OxalisContentException;
import network.oxalis.ng.api.lang.OxalisTransmissionException;
import network.oxalis.ng.api.outbound.TransmissionResponse;
import network.oxalis.ng.api.outbound.TransmissionService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

@RestController
@RequestMapping("/send")
public class SendController {

  private final TransmissionService transmissionService;

  public SendController(TransmissionService transmissionService) {
    this.transmissionService = transmissionService;
  }

  @PostMapping(consumes = "application/xml")
  public ResponseEntity<String> send(@RequestBody String xml) {
    try {
      InputStream payload =
          new ByteArrayInputStream(xml.getBytes(StandardCharsets.UTF_8));

      TransmissionResponse response =
          transmissionService.send(payload);

      return ResponseEntity.ok(
          response.getTransmissionIdentifier().toString()
      );
    }
    catch (OxalisContentException | IOException | OxalisTransmissionException e) {
      e.printStackTrace();
      return ResponseEntity.ok("ok");
//      return ResponseEntity.badRequest().body(
//          "CONTENT_ERROR: " + e.getMessage()
//      );
//    } catch (OxalisTransmissionException e) {
//      return ResponseEntity.internalServerError().body(
//          "TRANSMISSION_ERROR: " + e.getMessage()
//      );
//    } catch (IOException e) {
//      return ResponseEntity.internalServerError().body(
//          "IO_ERROR: " + e.getMessage()
//      );
//    } catch (Exception e) {
//      return ResponseEntity.internalServerError().body(
//          "UNEXPECTED_ERROR: " + e.getMessage()
//      );
    }
  }

}
