package mx.com.simio.companyverification.verification;

import mx.com.simio.companyverification.backend.dto.BackendResult;
import mx.com.simio.companyverification.backend.dto.BackendResultStatus;
import mx.com.simio.companyverification.backend.dto.CompanyView;
import mx.com.simio.companyverification.common.exception.VerificationNotFoundException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Transactional
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.NONE)
class VerificationServiceImplTest {

  @Autowired
  VerificationService service;

  @Test
  void stores_and_retrieves_match_result_with_nested_json() {
    UUID id = UUID.randomUUID();
    CompanyView first = new CompanyView("CIN1", "name-1",
        LocalDate.of(2023, 1, 1), "addr-1", true);
    CompanyView other = new CompanyView("CIN2", "name-2",
        LocalDate.of(2023, 2, 1), "addr-2", true);
    BackendResult result = BackendResult.match(first, List.of(other));

    service.store(id, "query-text", Instant.now(), result, VerificationSource.FREE);
    VerificationResponse response = service.findById(id);

    assertThat(response.verificationId()).isEqualTo(id);
    assertThat(response.queryText()).isEqualTo("query-text");
    assertThat(response.source()).isEqualTo(VerificationSource.FREE);
    assertThat(response.result().get("status").asText())
        .isEqualTo(BackendResultStatus.MATCH_FOUND.name());
    assertThat(response.result().get("firstMatch").get("cin").asString()).isEqualTo("CIN1");
    assertThat(response.result().get("otherResults")).hasSize(1);
  }

  @Test
  void stores_and_retrieves_unavailable_result_with_null_source() {
    UUID id = UUID.randomUUID();

    service.store(id, "q", Instant.now(), BackendResult.unavailable(), null);
    VerificationResponse response = service.findById(id);

    assertThat(response.source()).isNull();
    assertThat(response.result().get("status").asString()).isEqualTo(
        BackendResultStatus.THIRD_PARTIES_UNAVAILABLE.name());
  }

  @Test
  void throws_when_verification_not_found() {
    UUID missing = UUID.randomUUID();

    assertThatThrownBy(() -> service.findById(missing))
        .isInstanceOf(VerificationNotFoundException.class)
        .hasMessageContaining(missing.toString());
  }
}
