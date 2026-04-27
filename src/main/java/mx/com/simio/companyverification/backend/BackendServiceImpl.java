package mx.com.simio.companyverification.backend;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.com.simio.companyverification.backend.client.FreeCompanyClientDto;
import mx.com.simio.companyverification.backend.client.FreeThirdPartyClient;
import mx.com.simio.companyverification.backend.client.PremiumCompanyClientDto;
import mx.com.simio.companyverification.backend.client.PremiumThirdPartyClient;
import mx.com.simio.companyverification.backend.dto.BackendResult;
import mx.com.simio.companyverification.backend.dto.BackendServiceResponse;
import mx.com.simio.companyverification.backend.dto.CompanyView;
import mx.com.simio.companyverification.verification.VerificationService;
import mx.com.simio.companyverification.verification.VerificationSource;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class BackendServiceImpl implements BackendService {

  private final FreeThirdPartyClient freeClient;
  private final PremiumThirdPartyClient premiumClient;
  private final VerificationService verificationService;

  @Override
  public BackendServiceResponse verify(UUID verificationId, String query) {
    log.info("Processing verification query='{}'", query);

    Attempt result = tryFree(query).orElseGet(() -> tryPremium(query));

    verificationService.store(
        verificationId, query, Instant.now(), result.result(), result.source());

    return new BackendServiceResponse(verificationId, query, result.result());
  }

  private Optional<Attempt> tryFree(String query) {
    log.info("Attempting FREE third-party");

    return freeClient.search(query)
        .map(this::filterActiveFromFree)
        .filter(matches -> !matches.isEmpty())
        .map(matches -> new Attempt(buildResult(matches), VerificationSource.FREE));
  }

  private Attempt tryPremium(String query) {
    log.info("Falling back to PREMIUM third-party");

    Optional<List<PremiumCompanyClientDto>> response = premiumClient.search(query);

    if (response.isEmpty()) {
      log.warn("Both third-parties unavailable for query='{}'", query);

      return new Attempt(BackendResult.unavailable(), null);
    }

    List<CompanyView> matches = filterActiveFromPremium(response.get());

    if (matches.isEmpty()) {
      log.info("No active matches found in PREMIUM for query='{}'", query);

      return new Attempt(BackendResult.noResults(), VerificationSource.PREMIUM);
    }

    return new Attempt(buildResult(matches), VerificationSource.PREMIUM);
  }

  private List<CompanyView> filterActiveFromFree(List<FreeCompanyClientDto> list) {
    return list.stream()
        .filter(FreeCompanyClientDto::isActive)
        .map(c -> new CompanyView(c.cin(), c.name(), c.registrationDate(), c.address(),
            c.isActive()))
        .toList();
  }

  private List<CompanyView> filterActiveFromPremium(List<PremiumCompanyClientDto> list) {
    return list.stream()
        .filter(PremiumCompanyClientDto::isActive)
        .map(c -> new CompanyView(
            c.companyIdentificationNumber(),
            c.companyName(),
            c.registrationDate(),
            c.companyFullAddress(),
            c.isActive()))
        .toList();
  }

  private BackendResult buildResult(List<CompanyView> matches) {
    CompanyView first = matches.getFirst();
    List<CompanyView> others = matches.size() > 1 ? matches.subList(1, matches.size()) : List.of();
    return BackendResult.match(first, others);
  }

  private record Attempt(BackendResult result, VerificationSource source) {

  }
}