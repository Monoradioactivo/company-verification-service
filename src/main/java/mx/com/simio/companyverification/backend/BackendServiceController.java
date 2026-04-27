package mx.com.simio.companyverification.backend;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import mx.com.simio.companyverification.backend.dto.BackendServiceResponse;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/backend-service")
public class BackendServiceController {

  private final BackendService service;

  @GetMapping
  public BackendServiceResponse verify(@RequestParam @NotNull UUID verificationId,
      @RequestParam @NotBlank String query) {
    return service.verify(verificationId, query);
  }
}
