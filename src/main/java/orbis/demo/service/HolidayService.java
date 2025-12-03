package orbis.demo.service;

import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

import orbis.demo.api.OrbisApiClient;
import orbis.demo.api.OrbisApiClient.Holiday;

@Service
public class HolidayService {

  private static final Logger log = LoggerFactory.getLogger(HolidayService.class);

  /**
   * Valid ISO 3166-1 alpha-2 country codes.
   */
  private static final Set<String> VALID_COUNTRY_CODES = Set.of(Locale.getISOCountries());

  private final OrbisApiClient orbisApiClient;

  public HolidayService(OrbisApiClient orbisApiClient) {
    this.orbisApiClient = orbisApiClient;
  }

  /**
   * Validates that the country code is a valid ISO 3166-1 alpha-2 code.
   * 
   * @param countryCode the country code to validate
   * @throws IllegalArgumentException if the country code is invalid
   */
  public void validateCountryCode(String countryCode) {
    if (countryCode == null || countryCode.isBlank()) {
      throw new IllegalArgumentException("Country code is required");
    }
    String upperCode = countryCode.toUpperCase();
    if (!VALID_COUNTRY_CODES.contains(upperCode)) {
      throw new IllegalArgumentException(
          "Invalid country code: " + countryCode + ". Must be a valid ISO 3166-1 alpha-2 code.");
    }
  }

  /**
   * Checks if the given date is a holiday in the specified country.
   */
  public boolean isHoliday(String country, LocalDate date, String scope) {
    try {
      return orbisApiClient.isHoliday(country, date, scope);
    } catch (RestClientException e) {
      log.error("Failed to fetch holiday data from Orbis API: {}", e.getMessage());
      // Fallback to weekend check if API is unavailable
      int dayOfWeek = date.getDayOfWeek().getValue();
      return dayOfWeek == 6 || dayOfWeek == 7;
    }
  }

  /**
   * Gets the holiday name for the given date in the specified country.
   * Returns null if the date is not a holiday.
   */
  public String getHolidayName(String country, LocalDate date, String scope) {
    try {
      List<Holiday> holidays = orbisApiClient.getHolidays(country, date.getYear());
      return holidays.stream()
          .filter(h -> h.date().equals(date))
          .filter(h -> scope == null || scope.isBlank() || scope.equalsIgnoreCase(h.scope()))
          .map(Holiday::name)
          .findFirst()
          .orElse(null);
    } catch (RestClientException e) {
      log.error("Failed to fetch holiday name from Orbis API: {}", e.getMessage());
      // Check if it's a weekend (fallback)
      int dayOfWeek = date.getDayOfWeek().getValue();
      if (dayOfWeek == 6 || dayOfWeek == 7) {
        return "Weekend";
      }
      return null;
    }
  }

  /**
   * Checks if the given date falls on a weekend.
   */
  public boolean isWeekend(LocalDate date) {
    int dayOfWeek = date.getDayOfWeek().getValue();
    return dayOfWeek == 6 || dayOfWeek == 7;
  }

  public List<Holiday> getHolidays(String country, Integer year) {
    try {
      return orbisApiClient.getHolidays(country, year);
    } catch (RestClientException e) {
      log.error("Failed to fetch holidays from Orbis API: {}", e.getMessage());
      return List.of();
    }
  }
}
