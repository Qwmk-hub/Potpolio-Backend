package com.sungcheol.potpolio;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class PotpolioApplication {
    public static void main(String[] args) {
        SpringApplication.run(PotpolioApplication.class, args);
    }
}
