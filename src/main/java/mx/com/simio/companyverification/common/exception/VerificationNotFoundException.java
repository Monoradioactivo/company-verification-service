package mx.com.simio.companyverification.common.exception;

import java.util.UUID;

public class VerificationNotFoundException extends RuntimeException {

  public VerificationNotFoundException(UUID id) {
    super("Verification not found: " + id);
  }
}
