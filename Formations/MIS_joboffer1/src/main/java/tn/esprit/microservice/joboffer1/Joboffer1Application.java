package tn.esprit.microservice.joboffer1;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;

@SpringBootApplication
@EnableDiscoveryClient
public class Joboffer1Application {

    public static void main(String[] args) {
        SpringApplication.run(Joboffer1Application.class, args);
    }

}
