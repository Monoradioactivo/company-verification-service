package mx.com.simio.companyverification.verification;

import tools.jackson.databind.JsonNode;

import java.time.Instant;
import java.util.UUID;

public record VerificationResponse(UUID verificationId, String queryText, Instant timestamp,
                                   JsonNode result, VerificationSource source
) {

}