package com.company.attendance.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI (Swagger) 配置
 * 访问地址：http://localhost:8080/swagger-ui.html
 * JSON 文档：http://localhost:8080/v3/api-docs
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("企业员工考勤管理系统 API")
                        .version("1.0.0")
                        .description("基于 Spring Boot 3 + Vue 3 的前后端分离考勤管理系统，提供签到签退、请假审批、考勤统计与报表导出等 REST API。")
                        .contact(new Contact()
                                .name("开发团队")
                                .email("contact@example.com"))
                        .license(new License()
                                .name("MIT")
                                .url("https://opensource.org/licenses/MIT")));
    }
}
