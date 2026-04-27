package mx.com.simio.companyverification.verification;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import mx.com.simio.companyverification.common.exception.VerificationNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.ObjectMapper;

import java.time.Instant;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class VerificationServiceImpl implements VerificationService {

  private final ObjectMapper objectMapper;
  private final VerificationRepository repository;

  @Override
  @Transactional
  public void store(UUID verificationId, String queryText, Instant timestamp,
      Object result, VerificationSource source) {
    String resultJson = objectMapper.writeValueAsString(result);

    Verification entity = Verification.builder()
        .id(verificationId)
        .queryText(queryText)
        .timestamp(timestamp)
        .resultJson(resultJson)
        .source(source)
        .build();
    repository.save(entity);

    log.info("Stored verification id={} source={}", verificationId, source);
  }

  @Override
  @Transactional(readOnly = true)
  public VerificationResponse findById(UUID verificationId) {
    Verification entity = repository.findById(verificationId)
        .orElseThrow(() -> new VerificationNotFoundException(verificationId));

    return new VerificationResponse(
        entity.getId(),
        entity.getQueryText(),
        entity.getTimestamp(),
        objectMapper.readTree(entity.getResultJson()),
        entity.getSource());
  }
}
