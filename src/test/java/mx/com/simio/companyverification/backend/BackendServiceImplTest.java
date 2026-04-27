package mx.com.simio.companyverification.backend;

import mx.com.simio.companyverification.backend.client.FreeCompanyClientDto;
import mx.com.simio.companyverification.backend.client.FreeThirdPartyClient;
import mx.com.simio.companyverification.backend.client.PremiumCompanyClientDto;
import mx.com.simio.companyverification.backend.client.PremiumThirdPartyClient;
import mx.com.simio.companyverification.backend.dto.BackendResultStatus;
import mx.com.simio.companyverification.backend.dto.BackendServiceResponse;
import mx.com.simio.companyverification.verification.VerificationService;
import mx.com.simio.companyverification.verification.VerificationSource;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BackendServiceImplTest {

  @Mock
  FreeThirdPartyClient freeClient;
  @Mock
  PremiumThirdPartyClient premiumClient;
  @Mock
  VerificationService verificationService;

  @InjectMocks
  BackendServiceImpl service;

  private UUID verificationId;

  @BeforeEach
  void setUp() {
    verificationId = UUID.randomUUID();
  }

  @Test
  void returns_match_from_free_when_free_has_active_results() {
    FreeCompanyClientDto active = freeDto("CJQUNXGW", true);
    FreeCompanyClientDto inactive = freeDto("CJQXXXXX", false);
    when(freeClient.search("CJQ")).thenReturn(Optional.of(List.of(active, inactive)));

    BackendServiceResponse response = service.verify(verificationId, "CJQ");

    assertThat(response.result().status()).isEqualTo(BackendResultStatus.MATCH_FOUND);
    assertThat(response.result().firstMatch().cin()).isEqualTo("CJQUNXGW");
    assertThat(response.result().otherResults()).isNull();
    verify(premiumClient, never()).search(any());
    verifyStoredWithSource(VerificationSource.FREE);
  }

  @Test
  void returns_match_with_other_results_when_multiple_active() {
    FreeCompanyClientDto first = freeDto("Q111", true);
    FreeCompanyClientDto second = freeDto("Q222", true);
    FreeCompanyClientDto third = freeDto("Q333", true);
    when(freeClient.search("Q")).thenReturn(Optional.of(List.of(first, second, third)));

    BackendServiceResponse response = service.verify(verificationId, "Q");

    assertThat(response.result().firstMatch().cin()).isEqualTo("Q111");
    assertThat(response.result().otherResults())
        .extracting("cin")
        .containsExactly("Q222", "Q333");
  }

  @Test
  void falls_back_to_premium_when_free_returns_503() {
    when(freeClient.search("CJQ")).thenReturn(Optional.empty());
    when(premiumClient.search("CJQ"))
        .thenReturn(Optional.of(List.of(premiumDto("CJQUNXGW", true))));

    BackendServiceResponse response = service.verify(verificationId, "CJQ");

    assertThat(response.result().status()).isEqualTo(BackendResultStatus.MATCH_FOUND);
    assertThat(response.result().firstMatch().cin()).isEqualTo("CJQUNXGW");
    verifyStoredWithSource(VerificationSource.PREMIUM);
  }

  @Test
  void falls_back_to_premium_when_free_returns_empty_list() {
    when(freeClient.search("XYZ")).thenReturn(Optional.of(List.of()));
    when(premiumClient.search("XYZ"))
        .thenReturn(Optional.of(List.of(premiumDto("XYZ123", true))));

    BackendServiceResponse response = service.verify(verificationId, "XYZ");

    assertThat(response.result().firstMatch().cin()).isEqualTo("XYZ123");
    verifyStoredWithSource(VerificationSource.PREMIUM);
  }

  @Test
  void falls_back_to_premium_when_free_returns_only_inactive() {
    when(freeClient.search("X")).thenReturn(Optional.of(List.of(freeDto("X1", false))));
    when(premiumClient.search("X"))
        .thenReturn(Optional.of(List.of(premiumDto("X2", true))));

    BackendServiceResponse response = service.verify(verificationId, "X");

    assertThat(response.result().firstMatch().cin()).isEqualTo("X2");
    verifyStoredWithSource(VerificationSource.PREMIUM);
  }

  @Test
  void returns_no_results_when_premium_returns_empty_after_free_fallback() {
    when(freeClient.search("NONE")).thenReturn(Optional.empty());
    when(premiumClient.search("NONE")).thenReturn(Optional.of(List.of()));

    BackendServiceResponse response = service.verify(verificationId, "NONE");

    assertThat(response.result().status()).isEqualTo(BackendResultStatus.NO_RESULTS);
    assertThat(response.result().firstMatch()).isNull();
    verifyStoredWithSource(VerificationSource.PREMIUM);
  }

  @Test
  void returns_unavailable_when_both_third_parties_fail() {
    when(freeClient.search("CJQ")).thenReturn(Optional.empty());
    when(premiumClient.search("CJQ")).thenReturn(Optional.empty());

    BackendServiceResponse response = service.verify(verificationId, "CJQ");

    assertThat(response.result().status()).isEqualTo(BackendResultStatus.THIRD_PARTIES_UNAVAILABLE);
    ArgumentCaptor<VerificationSource> sourceCaptor = ArgumentCaptor.forClass(
        VerificationSource.class);
    verify(verificationService).store(
        eq(verificationId), eq("CJQ"), any(Instant.class), any(), sourceCaptor.capture());
    assertThat(sourceCaptor.getValue()).isNull();
  }

  private void verifyStoredWithSource(VerificationSource expected) {
    verify(verificationService).store(
        eq(verificationId), any(), any(Instant.class), any(), eq(expected));
  }

  private FreeCompanyClientDto freeDto(String cin, boolean active) {
    return new FreeCompanyClientDto(cin, "name-" + cin, LocalDate.of(2023, 1, 1),
        "addr-" + cin, active);
  }

  private PremiumCompanyClientDto premiumDto(String cin, boolean active) {
    return new PremiumCompanyClientDto(cin, "name-" + cin, LocalDate.of(2023, 1, 1),
        "addr-" + cin, active);
  }
}
