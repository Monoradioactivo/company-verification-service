package mx.com.simio.companyverification.backend.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Optional;

@Slf4j
final class ThirdPartySearch {

  private ThirdPartySearch() {
  }

  static <T> Optional<List<T>> execute(RestClient client, String path, String query,
      ParameterizedTypeReference<List<T>> type, String clientName) {
    try {
      return Optional.ofNullable(client.get()
          .uri(u -> u.path(path).queryParam("query", query).build())
          .retrieve()
          .body(type));
    } catch (HttpServerErrorException ex) {
      if (ex.getStatusCode() == HttpStatus.SERVICE_UNAVAILABLE) {
        log.warn("{} third-party returned 503", clientName);

        return Optional.empty();
      }
      throw ex;
    }
  }
}
