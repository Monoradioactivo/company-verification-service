package mx.com.simio.companyverification.thirdparty.premium;

import com.fasterxml.jackson.annotation.JsonAlias;

import java.time.LocalDate;

public record PremiumCompanyResponse(String companyIdentificationNumber, String companyName,
                                     LocalDate registrationDate,
                                     @JsonAlias("fullAddress") String companyFullAddress,
                                     boolean isActive
) {

}
