package com.smarthealth.smart_healthcare_appointment.config;


import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())

                .authorizeHttpRequests(auth -> auth


                        .requestMatchers("/api/auth/**", "/error").permitAll()


                        .requestMatchers(HttpMethod.POST, "/api/doctors/**", "/api/patients/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/doctors/**", "/api/patients/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/doctors/**", "/api/patients/**")
                        .hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/doctors/**", "/api/patients/**")
                        .hasRole("ADMIN")


                        .requestMatchers(HttpMethod.POST, "/api/appointments/**")
                        .hasRole("PATIENT")
                        .requestMatchers(HttpMethod.PUT, "/api/appointments/*/cancel")
                        .hasRole("PATIENT")
                        .requestMatchers("/api/appointments/patient/**")
                        .hasRole("PATIENT")


                        .requestMatchers("/api/appointments/doctor/**")
                        .hasRole("DOCTOR")
                        .requestMatchers(HttpMethod.PUT, "/api/appointments/*/complete")
                        .hasRole("DOCTOR")


                        .requestMatchers(HttpMethod.POST, "/api/prescriptions/**")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/prescriptions/doctor/**")
                        .hasRole("DOCTOR")


                        .requestMatchers("/api/prescriptions/patient/**")
                        .hasRole("PATIENT")


                        .requestMatchers(HttpMethod.GET, "/api/prescriptions/**")
                        .hasAnyRole("DOCTOR", "PATIENT", "ADMIN")


                        .requestMatchers(HttpMethod.POST, "/api/records/**")
                        .hasRole("DOCTOR")
                        .requestMatchers("/api/records/doctor/**")
                        .hasRole("DOCTOR")


                        .requestMatchers("/api/records/patient/**")
                        .hasRole("PATIENT")


                        .requestMatchers(HttpMethod.GET, "/api/records/**")
                        .hasAnyRole("DOCTOR", "PATIENT", "ADMIN")


                        .anyRequest().authenticated()
                )


                .httpBasic(Customizer.withDefaults())


                .sessionManagement(sess ->
                        sess.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                );

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
