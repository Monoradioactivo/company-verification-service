package mx.com.simio.companyverification.thirdparty.free;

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
class FreeThirdPartyServiceTest {

  @Mock
  FreeCompanyJsonLoader loader;

  @InjectMocks
  FreeThirdPartyService service;

  @BeforeEach
  void setUp() {
    when(loader.load()).thenReturn(List.of(
        new FreeCompanyResponse("CJQUNXGW", "Ramirez-Sanchez",
            LocalDate.of(2023, 6, 9), "addr1", true),
        new FreeCompanyResponse("CAB0LZYU", "Smith Inc",
            LocalDate.of(2024, 3, 12), "addr2", true),
        new FreeCompanyResponse("H4NMZ4JX", "Ramirez-Ball",
            LocalDate.of(2020, 6, 29), "addr3", false)));
    service.init();
  }

  @Test
  void returns_matches_containing_cin_case_insensitive() {
    ReflectionTestUtils.setField(service, "failureRate", 0.0);

    List<FreeCompanyResponse> result = service.searchByCin("cjq");

    assertThat(result).hasSize(1);
    assertThat(result.getFirst().cin()).isEqualTo("CJQUNXGW");
  }

  @Test
  void returns_empty_when_no_cin_matches() {
    ReflectionTestUtils.setField(service, "failureRate", 0.0);

    List<FreeCompanyResponse> result = service.searchByCin("ZZZZZ");

    assertThat(result).isEmpty();
  }

  @Test
  void includes_inactive_companies_in_raw_results() {
    ReflectionTestUtils.setField(service, "failureRate", 0.0);

    List<FreeCompanyResponse> result = service.searchByCin("H4NMZ4JX");

    assertThat(result).hasSize(1);
    assertThat(result.get(0).isActive()).isFalse();
  }

  @Test
  void throws_simulated_unavailable_when_failure_rate_is_one() {
    ReflectionTestUtils.setField(service, "failureRate", 1.0);

    assertThatThrownBy(() -> service.searchByCin("CJQ"))
        .isInstanceOf(SimulatedUnavailableException.class)
        .hasMessageContaining("FREE");
  }

  @Test
  void never_throws_when_failure_rate_is_zero() {
    ReflectionTestUtils.setField(service, "failureRate", 0.0);

    for (int i = 0; i < 50; i++) {
      service.searchByCin("CJQ");
    }
  }
}