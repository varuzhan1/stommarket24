package com.stommarket24.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI stommarketApi() {
        return new OpenAPI().info(new Info()
                .title("Stommarket24 API")
                .version("v1")
                .description("""
                        REST API интернет-магазина Stommarket24 — один и тот же для сайта и будущих мобильных приложений (Flutter).
                        JSON в snake_case. Публичные методы: каталог, заказы, заявки на звонок.
                        Методы /api/v1/admin/** требуют входа через POST /api/v1/auth/login (cookie-сессия) учётной записью с ролью ADMIN."""));
    }
}
