package mx.com.simio.companyverification.thirdparty.free;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import mx.com.simio.companyverification.thirdparty.AbstractThirdPartyStubService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class FreeThirdPartyService extends AbstractThirdPartyStubService<FreeCompanyResponse> {

  private final FreeCompanyJsonLoader loader;

  @Value("${thirdparty.free.failure-rate}")
  private double failureRate;

  @PostConstruct
  void init() {
    companies = loader.load();
  }

  @Override
  protected String extractIdentifier(FreeCompanyResponse company) {
    return company.cin();
  }

  @Override
  protected String sourceName() {
    return "FREE";
  }

  @Override
  protected double failureRate() {
    return failureRate;
  }
}
