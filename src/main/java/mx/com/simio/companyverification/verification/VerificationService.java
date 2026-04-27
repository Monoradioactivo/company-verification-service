package mx.com.simio.companyverification.verification;

import java.time.Instant;
import java.util.UUID;

public interface VerificationService {

  void store(UUID verificationId, String queryText, Instant timestamp, Object result,
      VerificationSource source);

  VerificationResponse findById(UUID verificationId);
}
