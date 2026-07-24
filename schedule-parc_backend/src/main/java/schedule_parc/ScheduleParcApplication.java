package schedule_parc;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "schedule_parc")
public class ScheduleParcApplication {

	public static void main(String[] args) {
		SpringApplication.run(ScheduleParcApplication.class, args);
	}

}
