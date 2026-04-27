package mx.com.simio.companyverification.verification;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "verifications")
public class Verification {

  @Id
  @Column(name = "id", nullable = false, updatable = false)
  private UUID id;

  @Column(name = "query_text", nullable = false)
  private String queryText;

  @Column(name = "timestamp", nullable = false)
  private Instant timestamp;

  @Lob
  @Column(name = "result_json", nullable = false, columnDefinition = "CLOB")
  private String resultJson;

  @Enumerated(EnumType.STRING)
  @Column(name = "source", length = 10)
  private VerificationSource source;
}
