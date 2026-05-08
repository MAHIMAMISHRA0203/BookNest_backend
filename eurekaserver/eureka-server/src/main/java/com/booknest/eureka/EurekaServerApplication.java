package com.booknest.eureka;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.server.EnableEurekaServer;

/**
 * BookNest - Eureka Service Discovery Server
 * Dashboard → http://localhost:8761
 *
 * All microservices register here via:
 *   eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
 */
@SpringBootApplication
@EnableEurekaServer
public class EurekaServerApplication {
    public static void main(String[] args) {
        SpringApplication.run(EurekaServerApplication.class, args);
    }
}
