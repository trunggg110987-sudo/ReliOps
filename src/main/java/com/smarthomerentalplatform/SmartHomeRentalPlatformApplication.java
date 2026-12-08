package com.smarthomerentalplatform;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class SmartHomeRentalPlatformApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartHomeRentalPlatformApplication.class, args);
    }

}
