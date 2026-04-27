package mx.com.simio.companyverification.backend.client;

import java.time.LocalDate;

public record PremiumCompanyClientDto(String companyIdentificationNumber, String companyName,
                                      LocalDate registrationDate, String companyFullAddress,
                                      boolean isActive
) {

}
