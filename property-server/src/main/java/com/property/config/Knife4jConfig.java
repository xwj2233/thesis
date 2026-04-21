package com.property.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Knife4jConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("小区物业管理系统接口文档")
                        .description("基于Spring Boot + Vue的物业管理系统RESTful API")
                        .version("1.0")
                        .contact(new Contact().name("作者")));
    }
}
