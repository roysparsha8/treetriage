package org.microservicemanagement.treetriage;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class TreetriageApplication {
    public static void main(String[] args) {
        SpringApplication.run(TreetriageApplication.class, args);
    }
}
