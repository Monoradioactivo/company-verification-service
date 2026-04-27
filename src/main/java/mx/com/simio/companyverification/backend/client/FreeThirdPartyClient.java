package mx.com.simio.companyverification.backend.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class FreeThirdPartyClient {

  private static final ParameterizedTypeReference<List<FreeCompanyClientDto>> LIST_TYPE =
      new ParameterizedTypeReference<>() {
      };

  private final RestClient freeRestClient;

  public Optional<List<FreeCompanyClientDto>> search(String query) {
    return ThirdPartySearch.execute(freeRestClient, "/free-third-party", query, LIST_TYPE, "FREE");
  }
}
