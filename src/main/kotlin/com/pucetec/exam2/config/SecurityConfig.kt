package com.pucetec.exam2.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.HttpMethod
import org.springframework.security.config.Customizer
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun filterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() }
            .authorizeHttpRequests { auth ->
                // Endpoint PÚBLICO
                auth.requestMatchers(HttpMethod.GET, "/api/spaces").permitAll()
                // Endpoints PRIVADOS
                auth.anyRequest().authenticated()
            }
            .oauth2ResourceServer { oauth -> oauth.jwt(Customizer.withDefaults()) }

        return http.build()
    }
}