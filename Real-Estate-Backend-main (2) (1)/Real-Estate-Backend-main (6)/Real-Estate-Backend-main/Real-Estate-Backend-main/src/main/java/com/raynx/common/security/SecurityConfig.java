package com.raynx.common.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;


import java.util.List;

@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(
                "http://localhost:3000",
                "http://localhost:3001",
                "http://localhost:5173",
                "https://d10znsjvjukv5y.cloudfront.net"
                ));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .csrf(csrf -> csrf.disable())
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )

                .authorizeHttpRequests(auth -> auth

// =====================================================
// PUBLIC AUTH APIs
// =====================================================
                                .requestMatchers("/uploads/**").permitAll()
                                .requestMatchers("/api/upload/**").authenticated()
                                .requestMatchers("/api/auth/**").permitAll()


// =====================================================
// PUBLIC SEARCH
// =====================================================
                                .requestMatchers("/api/search").permitAll()
                                .requestMatchers("/api/search/popular").permitAll()
                                .requestMatchers("/api/search/suggestions").permitAll()

// =====================================================
//PAYMENT WEBHOOK
// =====================================================
                                .requestMatchers("/api/payments/webhook").permitAll()

// =====================================================
// PUBLIC SUBSCRIPTION PLANS
// =====================================================
                                .requestMatchers("/api/subscriptions/plans").permitAll()

// =====================================================
//FINANCE MODULE
// =====================================================
                                .requestMatchers("/api/finance/**")
                                .hasAnyRole("FINANCE_ADMIN","SUPER_ADMIN")

// =====================================================
//  PROPERTY MODULE
// =====================================================
                                .requestMatchers(HttpMethod.POST,"/api/properties")
                                .hasAnyRole("SELLER","BUILDER")

                                .requestMatchers(HttpMethod.PUT,"/api/properties/**")
                                .hasAnyRole("SELLER","BUILDER")

                                .requestMatchers(HttpMethod.DELETE,"/api/properties/**")
                                .hasAnyRole("SELLER","BUILDER","SUPER_ADMIN")

                                .requestMatchers(HttpMethod.GET,"/api/properties/**")
                                .permitAll()

// =====================================================
// PROJECTS (BUILDERS ONLY)
// =====================================================
                                .requestMatchers("/api/projects/**")
                                .hasRole("BUILDER")

// =====================================================
//  CRM LEADS
// =====================================================
                                .requestMatchers(HttpMethod.POST,"/api/leads")
                                .hasRole("BUYER")

                                .requestMatchers("/api/leads/**")
                                .hasAnyRole("BUYER","AGENT","ADMIN","SUPER_ADMIN")

// =====================================================
// TRANSACTIONS
// =====================================================
                                .requestMatchers("/api/transactions/initiate")
                                .hasRole("BUYER")

                                .requestMatchers("/api/transactions/**")
                                .authenticated()

// =====================================================
//  ADMIN TRANSACTIONS
// =====================================================
                                .requestMatchers("/api/admin/transactions/**")
                                .hasRole("SUPER_ADMIN")

// =====================================================
// ESCROW
// =====================================================
                                .requestMatchers("/api/escrow/**")
                                .hasRole("SUPER_ADMIN")

// =====================================================
// PAYMENTS
// =====================================================
                                .requestMatchers("/api/payments/initiate")
                                .hasRole("BUYER")

// =====================================================
//  NOTIFICATIONS
// =====================================================
                                .requestMatchers("/api/notifications/send")
                                .hasRole("SUPER_ADMIN")

                                .requestMatchers("/api/notifications/**")
                                .authenticated()

// =====================================================
//  DISPUTES
// =====================================================
                                .requestMatchers("/api/disputes/**")
                                .hasAnyRole("BUYER","SELLER")

                                .requestMatchers("/api/admin/disputes/**")
                                .hasAnyRole("ADMIN","SUPER_ADMIN")

// =====================================================
// USER SEARCH FEATURES
// =====================================================
                                .requestMatchers("/api/search/save").authenticated()
                                .requestMatchers("/api/search/saved/**").authenticated()
                                .requestMatchers("/api/search/shortlist/**").authenticated()

// =====================================================
//  PROFILE / TRUST
// =====================================================
                                .requestMatchers("/api/profile/**").authenticated()
                                .requestMatchers("/api/trust-score/**").authenticated()
                                .requestMatchers("/api/badges/**").authenticated()

                                .requestMatchers(HttpMethod.POST,"/api/ratings").authenticated()
                                .requestMatchers(HttpMethod.GET,"/api/ratings/**").permitAll()

// =====================================================
//  FILE UPLOAD
// =====================================================
                                .requestMatchers("/api/upload/**").authenticated()

// =====================================================
//  PROPERTY VERIFICATION
// =====================================================
                                .requestMatchers("/api/admin/verification/**")
                                .hasRole("SUPER_ADMIN")

                                .requestMatchers("/api/verification/**")
                                .authenticated()

// =====================================================
//  VISITS
// =====================================================
                                .requestMatchers(HttpMethod.POST,"/api/visits")
                                .hasRole("BUYER")

                                .requestMatchers("/api/visits/agent")
                                .hasRole("AGENT")

                                .requestMatchers(HttpMethod.GET,"/api/visits/**")
                                .authenticated()

// =====================================================
//  KYC USER ACTIONS
// =====================================================
                                .requestMatchers("/api/kyc/upload")
                                .hasAnyRole("BUYER","SELLER","BUILDER","AGENT")

                                .requestMatchers("/api/kyc/status")
                                .hasAnyRole("BUYER","SELLER","BUILDER","AGENT")

// =====================================================
//  ADMIN KYC
// =====================================================
                                .requestMatchers("/api/admin/kyc/**")
                                .hasAnyRole("ADMIN","SUPER_ADMIN")

// =====================================================
//  DASHBOARDS
// =====================================================
                                .requestMatchers("/api/buyer/**").hasRole("BUYER")
                                .requestMatchers("/api/seller/**").hasRole("SELLER")
                                .requestMatchers("/api/builder/**").hasRole("BUILDER")
                                .requestMatchers("/api/agent/**").hasRole("AGENT")
                                .requestMatchers("/api/superadmin/**").hasRole("SUPER_ADMIN")

// =====================================================
//  AI / ANALYTICS
// =====================================================
                                .requestMatchers("/api/ai/**").authenticated()

                                .requestMatchers("/api/analytics/**")
                                .hasAnyRole("ADMIN","SUPER_ADMIN")

// =====================================================
// SUBSCRIPTIONS
// =====================================================
                                .requestMatchers("/api/subscriptions/**")
                                .hasRole("BUILDER")

// =====================================================
//  PARTNER SERVICES (PUBLIC)
// =====================================================
                                .requestMatchers("/api/services/**").permitAll()

// =====================================================
// GENERAL ADMIN RULE (MUST BE LAST)
// =====================================================
                                .requestMatchers("/api/admin/**")
                                .hasAnyRole("ADMIN","SUPER_ADMIN")

// =====================================================
// DEFAULT
// =====================================================
                                .anyRequest().authenticated()
                )
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();

    }

}