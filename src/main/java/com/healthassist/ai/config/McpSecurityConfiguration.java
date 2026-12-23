package com.healthassist.ai.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Configuration
public class McpSecurityConfiguration {

    @Bean
    public PasswordEncoder passwordEncoder() {

        return PasswordEncoderFactories
                .createDelegatingPasswordEncoder();
    }

    @Bean
    public UserDetailsService mcpUsers(
            PasswordEncoder passwordEncoder,
            @Value("${MCP_DEV_PASSWORD}") String password) {

        if (password.length() < 16) {
            throw new IllegalArgumentException(
                    "MCP password must contain at least 16 characters");
        }

        return new InMemoryUserDetailsManager(
                User.withUsername("mcp-dev")
                        .password(passwordEncoder.encode(password))
                        .roles("MCP_CLIENT")
                        .build()
        );
    }

    @Bean
    public SecurityFilterChain mcpSecurityFilterChain(
            HttpSecurity http) throws Exception {

        http.securityMatcher(
                        "/mcp",
                        "/mcp/**",
                        "/actuator",
                        "/actuator/**",
                        "/api/**")

                .authorizeHttpRequests(auth -> auth
                        .anyRequest().hasRole("MCP_CLIENT"))

                .httpBasic(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session -> session
                        .sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .addFilterBefore(
                        new OncePerRequestFilter() {

                            @Override
                            protected void doFilterInternal(
                                    HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
                                    throws ServletException, IOException {

                                String host = request.getHeader("Host");

                                boolean validHost =
                                        "localhost:8080"
                                                .equalsIgnoreCase(host)
                                                || "127.0.0.1:8080"
                                                .equalsIgnoreCase(host);

                                if (!validHost
                                        || request.getHeader("Origin") != null) {

                                    response.setStatus(
                                            HttpServletResponse.SC_FORBIDDEN);
                                    return;
                                }

                                filterChain.doFilter(request, response);
                            }
                        },
                        BasicAuthenticationFilter.class
                );

        return http.build();
    }
}