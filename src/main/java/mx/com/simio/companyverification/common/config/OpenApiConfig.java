package mx.com.simio.companyverification.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

  @Bean
  OpenAPI companyVerificationOpenApi() {
    return new OpenAPI()
        .info(new Info()
            .title("Company Verification Service")
            .description("Backend service with FREE/PREMIUM third-party fallback")
            .version("v1"));
  }
}
