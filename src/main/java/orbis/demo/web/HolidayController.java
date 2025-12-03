package orbis.demo.web;

import java.time.LocalDate;
import java.util.concurrent.ThreadLocalRandom;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import orbis.demo.service.HolidayService;

@Controller
public class HolidayController {

  private final HolidayService holidayService;

  public HolidayController(HolidayService holidayService) {
    this.holidayService = holidayService;
  }

  @GetMapping("/")
  public String index(Model model) {
    model.addAttribute("date", LocalDate.now());
    return "index";
  }

  @GetMapping("/check")
  public String checkHoliday(@RequestParam(name = "country") String country,
      @RequestParam(name = "date") LocalDate date,
      @RequestParam(name = "scope", required = false) String scope,
      Model model) {
    boolean isHoliday = holidayService.isHoliday(country, date, scope);
    String scopeText = (scope != null && !scope.isEmpty()) ? " (" + scope + ")" : "";
    String message = String.format("Checking if %s is a holiday in %s%s...", date, country, scopeText);

    // Random chance to show "maybe" even when it's a holiday (roughly 1 in 5
    // chance)
    boolean showMaybe = isHoliday && ThreadLocalRandom.current().nextInt(5) == 0;

    model.addAttribute("country", country);
    model.addAttribute("date", date);
    model.addAttribute("scope", scope);
    model.addAttribute("message", message);
    model.addAttribute("result", isHoliday);
    model.addAttribute("maybe", showMaybe);
    model.addAttribute("checked", true);

    return "index";
  }
}
