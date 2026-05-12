package com.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/", "/auth/**", "/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                .requestMatchers("/founder/**").hasRole("FOUNDER")
                .requestMatchers("/learner/**").hasRole("LEARNER")
                .requestMatchers("/vendor/**").hasRole("VENDOR")
                .requestMatchers("/admin/**").hasRole("ADMIN")
                .requestMatchers("/forum/**").hasAnyRole("FOUNDER", "LEARNER", "VENDOR")
                .anyRequest().authenticated()
            )
            .formLogin(form -> form
                .loginPage("/auth/login")
                .loginProcessingUrl("/auth/login")
                .successHandler((request, response, authentication) -> {
                    var authorities = authentication.getAuthorities();
                    String redirectUrl = "/";
                    for (var authority : authorities) {
                        String role = authority.getAuthority();
                        if (role.equals("ROLE_FOUNDER")) {
                            redirectUrl = "/founder/dashboard";
                            break;
                        } else if (role.equals("ROLE_LEARNER")) {
                            redirectUrl = "/learner/dashboard";
                            break;
                        } else if (role.equals("ROLE_VENDOR")) {
                            redirectUrl = "/vendor/dashboard";
                            break;
                        } else if (role.equals("ROLE_ADMIN")) {
                            redirectUrl = "/admin/dashboard";
                            break;
                        }
                    }
                    response.sendRedirect(redirectUrl);
                })
                .failureUrl("/auth/login?error=true")
                .permitAll()
            )
            .logout(logout -> logout
                .logoutUrl("/auth/logout")
                .logoutSuccessUrl("/auth/login?logout=true")
                .permitAll()
            );

        return http.build();
    }
}
