package com.qqquerx;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@OpenAPIDefinition(info = @Info(title = "Notes API", version = "1.0", description = "Учебный API для заметок"))
@SpringBootApplication
public class SpringFirstProjectApplication {
    public static void main(String[] args) {
        SpringApplication.run(SpringFirstProjectApplication.class, args);
    }
}
