package orbis.demo.web;

import java.time.LocalDate;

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
      Model model) {
    boolean isHoliday = holidayService.isHoliday(country, date);
    String message = String.format("Checking if %s is a holiday in %s...", date, country);

    model.addAttribute("country", country);
    model.addAttribute("date", date);
    model.addAttribute("message", message);
    model.addAttribute("result", isHoliday);
    model.addAttribute("checked", true);

    return "index";
  }
}
