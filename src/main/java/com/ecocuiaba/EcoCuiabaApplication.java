package com.ecocuiaba;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class EcoCuiabaApplication {

    public static void main(String[] args) {
        SpringApplication.run(EcoCuiabaApplication.class, args);
    }

}