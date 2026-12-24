package dev.parcel.api;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class ParcelApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(ParcelApiApplication.class, args);
    }
}
