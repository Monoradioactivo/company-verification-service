package mx.com.simio.companyverification.backend;

import mx.com.simio.companyverification.backend.dto.BackendServiceResponse;

import java.util.UUID;

public interface BackendService {

  BackendServiceResponse verify(UUID verificationId, String query);
}
