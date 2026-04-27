package mx.com.simio.companyverification.thirdparty.free;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.com.simio.companyverification.thirdparty.JsonListLoader;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
class FreeCompanyJsonLoader {

  private static final String RESOURCE_PATH = "data/free_service_companies.json";

  private final ObjectMapper objectMapper;

  List<FreeCompanyResponse> load() {
    List<FreeCompanyResponse> companies = JsonListLoader.load(objectMapper, RESOURCE_PATH,
        FreeCompanyResponse.class);

    log.info("Loaded {} companies from FREE dataset", companies.size());

    return List.copyOf(companies);
  }
}
