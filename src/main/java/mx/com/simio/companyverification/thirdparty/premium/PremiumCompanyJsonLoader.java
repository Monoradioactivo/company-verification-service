package mx.com.simio.companyverification.thirdparty.premium;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.com.simio.companyverification.thirdparty.JsonListLoader;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class PremiumCompanyJsonLoader {

  private static final String RESOURCE_PATH = "data/premium_service_companies.json";

  private final ObjectMapper objectMapper;

  List<PremiumCompanyResponse> load() {
    List<PremiumCompanyResponse> companies = JsonListLoader.load(objectMapper, RESOURCE_PATH,
        PremiumCompanyResponse.class);
    log.info("Loaded {} companies from PREMIUM dataset", companies.size());

    return List.copyOf(companies);
  }
}
