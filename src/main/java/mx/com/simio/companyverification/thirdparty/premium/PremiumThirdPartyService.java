package mx.com.simio.companyverification.thirdparty.premium;

import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import mx.com.simio.companyverification.thirdparty.AbstractThirdPartyStubService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PremiumThirdPartyService extends AbstractThirdPartyStubService<PremiumCompanyResponse> {

  private final PremiumCompanyJsonLoader loader;

  @Value("${thirdparty.premium.failure-rate}")
  private double failureRate;

  @PostConstruct
  void init() {
    companies = loader.load();
  }

  @Override
  protected String extractIdentifier(PremiumCompanyResponse company) {
    return company.companyIdentificationNumber();
  }

  @Override
  protected String sourceName() {
    return "PREMIUM";
  }

  @Override
  protected double failureRate() {
    return failureRate;
  }
}
