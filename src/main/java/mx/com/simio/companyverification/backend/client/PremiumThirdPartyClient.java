package mx.com.simio.companyverification.backend.client;

import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class PremiumThirdPartyClient {

  private static final ParameterizedTypeReference<List<PremiumCompanyClientDto>> LIST_TYPE =
      new ParameterizedTypeReference<>() {};

  private final RestClient premiumRestClient;

  public Optional<List<PremiumCompanyClientDto>> search(String query) {
    return ThirdPartySearch.execute(premiumRestClient, "/premium-third-party", query, LIST_TYPE,
        "PREMIUM");
  }
}
