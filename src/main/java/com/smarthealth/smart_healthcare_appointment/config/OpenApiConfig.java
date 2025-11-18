package com.smarthealth.smart_healthcare_appointment.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {
    @Bean
    public OpenAPI smartHealthcareOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Smart Healthcare Appointment System API")
                        .version("1.0.0")
                        .description("REST API for managing doctors, patients, appointments, prescriptions and medical records."));
    }
}
