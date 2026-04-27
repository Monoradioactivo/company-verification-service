package mx.com.simio.companyverification.backend.client;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "thirdparty")
public record ThirdPartyProperties(Endpoint free, Endpoint premium) {

  public record Endpoint(String baseUrl) {

  }
}
