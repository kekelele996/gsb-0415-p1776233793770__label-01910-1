package com.sleep;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
@MapperScan("com.sleep.mapper")
public class SleepManagementApplication {
    public static void main(String[] args) {
        SpringApplication.run(SleepManagementApplication.class, args);
    }
}
