package mx.com.simio.companyverification.backend.dto;

import java.util.UUID;

public record BackendServiceResponse(UUID verificationId, String query, BackendResult result
) {

}
