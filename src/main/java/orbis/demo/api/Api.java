package orbis.demo.api;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@ConfigurationProperties(prefix = "external.api")
public class Api {
  private String orbisUrl;

  public String getOrbisUrl() {
    return orbisUrl;
  }

  public void setOrbisUrl(String orbisUrl) {
    this.orbisUrl = orbisUrl;
  }
}
