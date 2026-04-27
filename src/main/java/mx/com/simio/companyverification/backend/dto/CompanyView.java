package mx.com.simio.companyverification.backend.dto;

import java.time.LocalDate;

public record CompanyView(String cin, String name, LocalDate registrationDate, String address,
                          boolean isActive
) {

}
