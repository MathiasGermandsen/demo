package orbis.demo.api;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.oauth2.client.OAuth2AuthorizeRequest;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClient;
import org.springframework.security.oauth2.client.OAuth2AuthorizedClientManager;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

@Component
public class OrbisApiClient {

  private static final Logger log = LoggerFactory.getLogger(OrbisApiClient.class);
  private static final String CLIENT_REGISTRATION_ID = "orbis-client";

  private final RestTemplate restTemplate;
  private final Api apiConfig;
  private final OAuth2AuthorizedClientManager clientManager;

  public OrbisApiClient(RestTemplate restTemplate, Api apiConfig, OAuth2AuthorizedClientManager clientManager) {
    this.restTemplate = restTemplate;
    this.apiConfig = apiConfig;
    this.clientManager = clientManager;
  }

  private String getAccessToken() {
    OAuth2AuthorizeRequest authorizeRequest = OAuth2AuthorizeRequest
        .withClientRegistrationId(CLIENT_REGISTRATION_ID)
        .principal("orbis-api-client")
        .build();

    OAuth2AuthorizedClient authorizedClient = clientManager.authorize(authorizeRequest);
    if (authorizedClient == null || authorizedClient.getAccessToken() == null) {
      throw new UnauthorizedException("Failed to obtain access token for Orbis API");
    }
    return authorizedClient.getAccessToken().getTokenValue();
  }

  private HttpEntity<String> createAuthenticatedRequest() {
    HttpHeaders headers = new HttpHeaders();
    headers.setBearerAuth(getAccessToken());
    return new HttpEntity<>(headers);
  }

  public List<Country> getCountries() {
    String url = getBaseUrl() + "/countries";
    log.info("Fetching countries from Orbis API: {}", url);

    try {
      ResponseEntity<Country[]> response = restTemplate.exchange(
          url,
          HttpMethod.GET,
          createAuthenticatedRequest(),
          Country[].class);

      return response.getBody() != null ? Arrays.asList(response.getBody()) : List.of();
    } catch (HttpClientErrorException e) {
      if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
        throw new UnauthorizedException("Unauthorized access to Orbis API - invalid or missing token");
      }
      throw e;
    }
  }

  public List<Holiday> getHolidays(String countryCode, Integer year) {
    String url = getBaseUrl() + "/holidays/" + countryCode;
    if (year != null) {
      url += "?year=" + year;
    }

    log.info("Fetching holidays from Orbis API: {}", url);

    try {
      ResponseEntity<Holiday[]> response = restTemplate.exchange(
          url,
          HttpMethod.GET,
          createAuthenticatedRequest(),
          Holiday[].class);

      return response.getBody() != null ? Arrays.asList(response.getBody()) : List.of();
    } catch (HttpClientErrorException e) {
      if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
        throw new UnauthorizedException("Unauthorized access to Orbis API - invalid or missing token");
      }
      throw e;
    }
  }

  public boolean isHoliday(String countryCode, LocalDate date, String scope) {
    try {
      String url = getBaseUrl() + "/holidays/" + countryCode + "/date/" + date.toString();
      if (scope != null && !scope.isEmpty()) {
        url += "?scope=" + scope;
      }

      log.info("Checking holiday from Orbis API: {}", url);

      // The API returns a plain boolean
      ResponseEntity<Boolean> response = restTemplate.exchange(
          url,
          HttpMethod.GET,
          createAuthenticatedRequest(),
          Boolean.class);

      return response.getBody() != null && response.getBody();

    } catch (HttpClientErrorException e) {
      if (e.getStatusCode() == HttpStatus.UNAUTHORIZED) {
        throw new UnauthorizedException("Unauthorized access to Orbis API - invalid or missing token");
      }
      log.error("Failed to check holiday from Orbis API: {}", e.getMessage());
      throw e;
    } catch (RestClientException e) {
      log.error("Failed to check holiday from Orbis API: {}", e.getMessage());
      throw e;
    }
  }

  private String getBaseUrl() {
    // Remove /holidays suffix if present in the config URL
    String url = apiConfig.getOrbisUrl();
    if (url.endsWith("/holidays")) {
      return url.substring(0, url.length() - "/holidays".length());
    }
    return url;
  }

  // Custom exception for unauthorized access
  public static class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) {
      super(message);
    }
  }

  // DTOs
  public record Country(String code, String name) {
  }

  public record Holiday(String name, LocalDate date, String type, String scope) {
  }
}
