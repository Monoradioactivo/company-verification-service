package mx.com.simio.companyverification.thirdparty.free;

import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/free-third-party")
public class FreeThirdPartyController {

  private final FreeThirdPartyService service;

  @GetMapping
  public List<FreeCompanyResponse> search(@RequestParam @NotBlank String query) {
    return service.searchByCin(query);
  }
}
