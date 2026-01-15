package com.tradehub.marketplace;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@SpringBootApplication
@EnableJpaAuditing
public class TradeHubApplication {
    public static void main(String[] args) {
        SpringApplication.run(TradeHubApplication.class, args);
    }
}
