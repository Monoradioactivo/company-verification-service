package mx.com.simio.companyverification.backend.client;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

@Configuration
@EnableConfigurationProperties(ThirdPartyProperties.class)
class RestClientConfig {

  @Bean
  RestClient freeRestClient(ThirdPartyProperties props, RestClient.Builder builder) {
    return builder.baseUrl(props.free().baseUrl()).build();
  }

  @Bean
  RestClient premiumRestClient(ThirdPartyProperties props, RestClient.Builder builder) {
    return builder.baseUrl(props.premium().baseUrl()).build();
  }
}
