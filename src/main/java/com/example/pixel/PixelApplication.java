package com.example.pixel;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@SpringBootApplication
public class PixelApplication {
    private static final Logger logger = LoggerFactory.getLogger(PixelApplication.class);

    public static void main(String[] args) {
        SpringApplication.run(PixelApplication.class, args);
        logger.info("访问 URL: http://127.0.0.1:8081");
    }
}
