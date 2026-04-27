package mx.com.simio.companyverification.thirdparty;

import mx.com.simio.companyverification.common.exception.SimulatedUnavailableException;

import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public abstract class AbstractThirdPartyStubService<T> {

  protected List<T> companies;

  protected abstract String extractIdentifier(T company);

  protected abstract String sourceName();

  protected abstract double failureRate();

  public List<T> searchByCin(String query) {
    if (ThreadLocalRandom.current().nextDouble() < failureRate()) {
      throw new SimulatedUnavailableException(sourceName());
    }

    String normalized = query.trim().toUpperCase();

    return companies.stream()
        .filter(c -> {
          String id = extractIdentifier(c);
          return id != null && id.toUpperCase().contains(normalized);
        })
        .toList();
  }
}
