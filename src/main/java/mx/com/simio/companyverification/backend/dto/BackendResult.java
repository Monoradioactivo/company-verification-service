package mx.com.simio.companyverification.backend.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record BackendResult(BackendResultStatus status, CompanyView firstMatch,
                            List<CompanyView> otherResults
) {

  public static BackendResult match(CompanyView first, List<CompanyView> others) {
    List<CompanyView> otherResults = (others == null || others.isEmpty()) ? null : others;
    return new BackendResult(BackendResultStatus.MATCH_FOUND, first, otherResults);
  }

  public static BackendResult noResults() {
    return new BackendResult(BackendResultStatus.NO_RESULTS, null, null);
  }

  public static BackendResult unavailable() {
    return new BackendResult(BackendResultStatus.THIRD_PARTIES_UNAVAILABLE, null, null);
  }
}
