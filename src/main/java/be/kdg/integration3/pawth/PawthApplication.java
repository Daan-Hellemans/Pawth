package be.kdg.integration3.pawth;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PawthApplication {

    public static void main(String[] args) {
        SpringApplication.run(PawthApplication.class, args);
    }

}
