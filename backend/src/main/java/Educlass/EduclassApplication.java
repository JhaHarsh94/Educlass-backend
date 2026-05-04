package Educlass;

import java.util.concurrent.ThreadLocalRandom;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.web.client.RestTemplate;

@SpringBootApplication
public class EduclassApplication {

	public static void main(String[] args) {
		SpringApplication.run(EduclassApplication.class, args);
		System.out.println("hello");
		int num=ThreadLocalRandom.current().nextInt(1,101);
	    System.out.println(num);
	}

	@Bean
	public RestTemplate restTemplate(){
		return new RestTemplate();
	}

}
