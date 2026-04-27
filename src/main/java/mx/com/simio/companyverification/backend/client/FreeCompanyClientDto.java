package mx.com.simio.companyverification.backend.client;

import tools.jackson.databind.PropertyNamingStrategies;
import tools.jackson.databind.annotation.JsonNaming;

import java.time.LocalDate;

@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public record FreeCompanyClientDto(String cin, String name, LocalDate registrationDate,
                                   String address, boolean isActive
) {

}
