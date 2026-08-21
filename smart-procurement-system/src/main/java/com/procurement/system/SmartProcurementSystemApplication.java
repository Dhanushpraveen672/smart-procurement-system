package com.procurement.system;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class SmartProcurementSystemApplication {

    public static void main(String[] args) {
        SpringApplication.run(SmartProcurementSystemApplication.class, args);
    }
}

