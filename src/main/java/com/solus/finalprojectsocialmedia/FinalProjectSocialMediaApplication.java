package com.solus.finalprojectsocialmedia;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
@Slf4j
public class FinalProjectSocialMediaApplication {

    public static void main(String[] args) {
        SpringApplication.run(FinalProjectSocialMediaApplication.class, args);

    }



}
