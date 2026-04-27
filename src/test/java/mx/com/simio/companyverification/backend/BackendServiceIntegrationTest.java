package mx.com.simio.companyverification.backend;

import com.github.tomakehurst.wiremock.WireMockServer;
import com.github.tomakehurst.wiremock.client.WireMock;
import com.github.tomakehurst.wiremock.core.WireMockConfiguration;
import mx.com.simio.companyverification.backend.dto.BackendResultStatus;
import mx.com.simio.companyverification.backend.dto.BackendServiceResponse;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.UUID;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlPathEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class BackendServiceIntegrationTest {

  private static WireMockServer freeMock;
  private static WireMockServer premiumMock;

  @Autowired
  BackendService backendService;

  @BeforeAll
  static void startMocks() {
    freeMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
    premiumMock = new WireMockServer(WireMockConfiguration.options().dynamicPort());
    freeMock.start();
    premiumMock.start();
  }

  @AfterAll
  static void stopMocks() {
    freeMock.stop();
    premiumMock.stop();
  }

  @AfterEach
  void resetMocks() {
    freeMock.resetAll();
    premiumMock.resetAll();
  }

  @DynamicPropertySource
  static void registerProperties(DynamicPropertyRegistry registry) {
    registry.add("thirdparty.free.base-url", () -> "http://localhost:" + freeMock.port());
    registry.add("thirdparty.premium.base-url", () -> "http://localhost:" + premiumMock.port());
    registry.add("thirdparty.free.failure-rate", () -> "0.0");
    registry.add("thirdparty.premium.failure-rate", () -> "0.0");
  }

  @Test
  void free_returns_match_no_fallback() {
    freeMock.stubFor(get(urlPathEqualTo("/free-third-party"))
        .willReturn(aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("""
                [{"cin":"CJQUNXGW","name":"Ramirez-Sanchez",
                  "registration_date":"2023-06-09",
                  "address":"addr1","is_active":true}]
                """)));

    BackendServiceResponse response = backendService.verify(UUID.randomUUID(), "CJQ");

    assertThat(response.result().status()).isEqualTo(BackendResultStatus.MATCH_FOUND);
    assertThat(response.result().firstMatch().cin()).isEqualTo("CJQUNXGW");
    premiumMock.verify(0, WireMock.getRequestedFor(urlPathEqualTo("/premium-third-party")));
  }

  @Test
  void free_503_triggers_premium_fallback() {
    freeMock.stubFor(get(urlPathEqualTo("/free-third-party"))
        .willReturn(aResponse().withStatus(503)));
    premiumMock.stubFor(get(urlPathEqualTo("/premium-third-party"))
        .willReturn(aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("""
                [{"companyIdentificationNumber":"CJQUNXGW","companyName":"Ramirez-Sanchez",
                  "registrationDate":"2023-06-09",
                  "companyFullAddress":"full-addr","isActive":true}]
                """)));

    BackendServiceResponse response = backendService.verify(UUID.randomUUID(), "CJQ");

    assertThat(response.result().status()).isEqualTo(BackendResultStatus.MATCH_FOUND);
    assertThat(response.result().firstMatch().address()).isEqualTo("full-addr");
    premiumMock.verify(1, WireMock.getRequestedFor(urlPathEqualTo("/premium-third-party")));
  }

  @Test
  void free_empty_triggers_premium_fallback() {
    freeMock.stubFor(get(urlPathEqualTo("/free-third-party"))
        .willReturn(aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("[]")));
    premiumMock.stubFor(get(urlPathEqualTo("/premium-third-party"))
        .willReturn(aResponse().withStatus(200)
            .withHeader("Content-Type", "application/json")
            .withBody("""
                [{"companyIdentificationNumber":"XYZ","companyName":"n",
                  "registrationDate":"2023-01-01",
                  "companyFullAddress":"a","isActive":true}]
                """)));

    BackendServiceResponse response = backendService.verify(UUID.randomUUID(), "XYZ");

    assertThat(response.result().firstMatch().cin()).isEqualTo("XYZ");
    premiumMock.verify(1, WireMock.getRequestedFor(urlPathEqualTo("/premium-third-party")));
  }

  @Test
  void both_down_returns_unavailable() {
    freeMock.stubFor(get(urlPathEqualTo("/free-third-party"))
        .willReturn(aResponse().withStatus(503)));
    premiumMock.stubFor(get(urlPathEqualTo("/premium-third-party"))
        .willReturn(aResponse().withStatus(503)));

    BackendServiceResponse response = backendService.verify(UUID.randomUUID(), "CJQ");

    assertThat(response.result().status())
        .isEqualTo(BackendResultStatus.THIRD_PARTIES_UNAVAILABLE);
  }
}