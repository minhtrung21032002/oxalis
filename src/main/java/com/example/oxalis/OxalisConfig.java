package com.example.oxalis;

import network.oxalis.ng.outbound.OxalisOutboundComponent;
import network.oxalis.ng.api.outbound.TransmissionService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OxalisConfig {

  private final OxalisOutboundComponent component = new OxalisOutboundComponent();

  @Bean
  public TransmissionService transmissionService() {
    return component.getTransmissionService();
  }
}
