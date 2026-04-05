package com.billing;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableAsync;

@SpringBootApplication
@EnableAsync
public class BillingEngineApplication {
    public static void main(String[] args) {
        SpringApplication.run(BillingEngineApplication.class, args);
    }
}
