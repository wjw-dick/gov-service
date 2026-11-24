package com.gov.service;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@EnableScheduling
@SpringBootApplication
@MapperScan("com.gov.service.mapper")
public class GovServiceApplication {
    public static void main(String[] args) {
        SpringApplication.run(GovServiceApplication.class, args);
    }
}
