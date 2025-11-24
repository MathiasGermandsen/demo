package orbis.demo.service;

import java.time.LocalDate;

import org.springframework.stereotype.Service;

@Service
public class HolidayService {

  public boolean isHoliday(String country, LocalDate date) {
    // TODO: Implement actual external service call
    // For now, we'll consider weekends as "holidays" for demonstration
    int dayOfWeek = date.getDayOfWeek().getValue();
    return dayOfWeek == 6 || dayOfWeek == 7;
  }
}
