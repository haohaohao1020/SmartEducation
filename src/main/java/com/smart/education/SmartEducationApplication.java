package com.smart.education;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.smart.education.mapper")
public class SmartEducationApplication {
    public static void main(String[] args) {
        SpringApplication.run(SmartEducationApplication.class, args);
    }
}
