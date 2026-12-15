package com.votenow;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;

@SpringBootApplication
@ConfigurationPropertiesScan
public class VoteNowApplication {

    public static void main(String[] args) {
        SpringApplication.run(VoteNowApplication.class, args);
    }
}
