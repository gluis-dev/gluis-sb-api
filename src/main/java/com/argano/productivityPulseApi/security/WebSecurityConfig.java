package com.argano.productivityPulseApi.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Configuration
@EnableWebSecurity
public class WebSecurityConfig {

    public static final String ADMIN = "admin";
    public static final String USER = "user";
    private final JwtAuthConverter jwtAuthConverter;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf().disable()
                .authorizeHttpRequests()
                .requestMatchers(HttpMethod.POST, "/users").permitAll()
                .requestMatchers(HttpMethod.GET, "/users").hasAnyRole(ADMIN)
                .requestMatchers(HttpMethod.GET, "/users/{userId}").hasAnyRole(USER)
                .requestMatchers(HttpMethod.PATCH, "/users/{userId}").hasAnyRole(USER)
                .requestMatchers(HttpMethod.DELETE, "/users/{userId}").hasAnyRole(USER)

                .requestMatchers(HttpMethod.POST, "/tasks").hasAnyRole(USER)
                .requestMatchers(HttpMethod.GET, "/tasks").hasAnyRole(USER)
                .requestMatchers(HttpMethod.GET, "/tasks/{taskId}").hasAnyRole(USER)
                .requestMatchers(HttpMethod.PATCH, "/tasks/{taskId}").hasAnyRole(USER)
                .requestMatchers(HttpMethod.DELETE, "/tasks/{taskId}").hasAnyRole(USER)

                .requestMatchers(HttpMethod.POST, "/pomodoros").hasAnyRole(USER)
                .requestMatchers(HttpMethod.GET, "/pomodoros").hasAnyRole(USER)
                .requestMatchers(HttpMethod.GET, "/pomodoros/{pomodoroId}").hasAnyRole(USER)
                .requestMatchers(HttpMethod.PATCH, "/pomodoros/{pomodoroId}").hasAnyRole(USER)
                .requestMatchers(HttpMethod.DELETE, "/pomodoros/{pomodoroId}").hasAnyRole(USER)

                .requestMatchers(HttpMethod.POST, "/meditations").hasAnyRole(USER)
                .requestMatchers(HttpMethod.GET, "/meditations").hasAnyRole(USER)
                .requestMatchers(HttpMethod.GET, "/meditations/meditationId").hasAnyRole(USER)
                .requestMatchers(HttpMethod.PATCH, "/meditations/meditationId").hasAnyRole(USER)
                .requestMatchers(HttpMethod.DELETE, "/meditations/meditationId").hasAnyRole(USER)
                .anyRequest().authenticated();
        http.oauth2ResourceServer()
                .jwt()
                .jwtAuthenticationConverter(jwtAuthConverter);
        http.sessionManagement().sessionCreationPolicy(SessionCreationPolicy.STATELESS);
        return http.build();
    }

}
