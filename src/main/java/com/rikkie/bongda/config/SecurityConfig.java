package com.rikkie.bongda.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                // Trang public - không cần đăng nhập
                .requestMatchers("/", "/home", "/login", "/register",
                    "/matches", "/matches/**", "/standings", "/standings/**",
                    "/teams", "/teams/**", "/news", "/news/**",
                    "/css/**", "/js/**", "/images/**", "/error").permitAll()
                // Chỉ ADMIN mới vào được /admin/**
                .requestMatchers("/admin/**").hasAuthority("ADMIN")
                // Các trang cần đăng nhập
                .requestMatchers("/profile").authenticated()
                .anyRequest().permitAll()
            )
            .formLogin(form -> form
                .loginPage("/login")
                .loginProcessingUrl("/login")
                .usernameParameter("username")
                .passwordParameter("password")
                .defaultSuccessUrl("/", true)
                .failureUrl("/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/logout")
                .logoutSuccessUrl("/login?logout=true")
                .invalidateHttpSession(true)
                .deleteCookies("JSESSIONID")
                .permitAll()
            );

        return http.build();
    }
}
