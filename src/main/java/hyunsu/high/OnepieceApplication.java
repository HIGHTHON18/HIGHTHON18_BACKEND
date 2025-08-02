package hyunsu.high;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.scheduling.annotation.EnableAsync;

@EnableAsync
@SpringBootApplication
@ConfigurationPropertiesScan(basePackages = "hyunsu.high")
public class OnepieceApplication {

  public static void main(String[] args) {
    SpringApplication.run(OnepieceApplication.class, args);
  }
}
