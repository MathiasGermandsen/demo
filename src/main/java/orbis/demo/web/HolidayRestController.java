package orbis.demo.web;

import java.time.LocalDate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import orbis.demo.service.HolidayService;

@RestController
@RequestMapping("/api/holidays")
public class HolidayRestController {

  private final HolidayService holidayService;

  public HolidayRestController(HolidayService holidayService) {
    this.holidayService = holidayService;
  }

  public record HolidayCheckRequest(
      String countryCode,
      LocalDate date,
      String scope) {
  }

  public record HolidayCheckResponse(
      String countryCode,
      LocalDate date,
      String scope,
      boolean isHoliday,
      String holidayName) {
  }

  @PostMapping("/check")
  public ResponseEntity<HolidayCheckResponse> checkHoliday(@RequestBody HolidayCheckRequest request) {
    // Validate country code
    holidayService.validateCountryCode(request.countryCode());

    boolean isHoliday = holidayService.isHoliday(request.countryCode(), request.date(), request.scope());
    String holidayName = null;

    if (isHoliday) {
      holidayName = holidayService.getHolidayName(request.countryCode(), request.date(), request.scope());
    }

    var response = new HolidayCheckResponse(
        request.countryCode(),
        request.date(),
        request.scope(),
        isHoliday,
        holidayName);

    return ResponseEntity.ok(response);
  }
}
