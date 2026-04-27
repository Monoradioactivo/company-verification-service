package mx.com.simio.companyverification.thirdparty.premium;

import mx.com.simio.companyverification.common.exception.SimulatedUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PremiumThirdPartyServiceTest {

  @Mock
  PremiumCompanyJsonLoader loader;

  @InjectMocks
  PremiumThirdPartyService service;

  @BeforeEach
  void setUp() {
    when(loader.load()).thenReturn(List.of(
        new PremiumCompanyResponse("F8OY0O0W", "Young, Gomez and Thompson",
            LocalDate.of(2020, 9, 21), "full-addr-1", false),
        new PremiumCompanyResponse("CJQUNXGW", "Ramirez-Sanchez",
            LocalDate.of(2023, 6, 9), "full-addr-2", true)));
    service.init();
  }

  @Test
  void returns_matches_containing_cin_case_insensitive() {
    ReflectionTestUtils.setField(service, "failureRate", 0.0);

    List<PremiumCompanyResponse> result = service.searchByCin("cjq");

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().companyIdentificationNumber()).isEqualTo("CJQUNXGW");
    assertThat(result.getFirst().companyFullAddress()).isEqualTo("full-addr-2");
  }

  @Test
  void throws_simulated_unavailable_when_failure_rate_is_one() {
    ReflectionTestUtils.setField(service, "failureRate", 1.0);

    assertThatThrownBy(() -> service.searchByCin("CJQ"))
        .isInstanceOf(SimulatedUnavailableException.class)
        .hasMessageContaining("PREMIUM");
  }
}
