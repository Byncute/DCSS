package com.example.demo;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan; // Thêm dòng này

@SpringBootApplication
@ComponentScan(basePackages = "com.example.demo") // Dòng lệnh ép buộc quét toàn bộ dự án
public class DemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(DemoApplication.class, args);
    }

}