package network.oxalis.ng.sub.inbound;

import jakarta.inject.Inject;
import jakarta.inject.Named;
import jakarta.inject.Singleton;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import network.oxalis.ng.api.model.TransmissionIdentifier;
import network.oxalis.ng.api.persist.PayloadPersister;
import network.oxalis.ng.api.util.Type;
import network.oxalis.ng.commons.persist.DefaultPersister;
import network.oxalis.vefa.peppol.common.model.Header;

@Singleton
@Named("interceptor")
@Type("interceptor")
public class InterceptingPayloadPersister implements PayloadPersister {
  static {
    System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
    System.out.println("OXALIS LOADER: InterceptingPayloadPersister is being loaded!");
    System.out.println("!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!!");
  }
  private final PayloadPersister delegate;

  @Inject
  public InterceptingPayloadPersister(@Named("default") PayloadPersister delegate) {
    this.delegate = delegate;
  }

  @Override
  public Path persist(
      TransmissionIdentifier transmissionId,
      Header header,
      InputStream inputStream
  ) throws IOException {

    // Note: readAllBytes is fine for small files, but careful with very large Peppol docs
    byte[] bytes = inputStream.readAllBytes();

    // Ensure the directory exists or use a valid path for your OS
    Files.write(
        Path.of("/tmp/intercepted-" + transmissionId.getIdentifier() + ".xml"),
        bytes
    );

    InputStream replayStream = new ByteArrayInputStream(bytes);

    // Delegate to the actual default storage logic
    return delegate.persist(transmissionId, header, replayStream);
  }
}