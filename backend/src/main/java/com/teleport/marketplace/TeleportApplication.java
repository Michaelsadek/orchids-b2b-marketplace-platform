package com.teleport.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TeleportApplication {
    public static void main(String[] args) {
        SpringApplication.run(TeleportApplication.class, args);
    }
}
