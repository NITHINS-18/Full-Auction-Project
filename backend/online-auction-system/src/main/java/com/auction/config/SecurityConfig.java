package com.auction.config;

import com.auction.security.JwtAuthenticationFilter;
import com.auction.security.UserDetailsServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.core.annotation.Order;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Bean
    public JwtAuthenticationFilter jwtAuthenticationFilter() {
        return new JwtAuthenticationFilter();
    }


@Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    @Order(1)
    public SecurityFilterChain authSecurityFilterChain(HttpSecurity http) throws Exception {
        http
            .securityMatcher("/api/auth/**")
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .httpBasic(httpBasic -> httpBasic.disable())
            .formLogin(formLogin -> formLogin.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .csrf(csrf -> csrf.disable())
            .httpBasic(httpBasic -> httpBasic.disable())
            .formLogin(formLogin -> formLogin.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authenticationProvider(authenticationProvider())
            .addFilterBefore(jwtAuthenticationFilter(), UsernamePasswordAuthenticationFilter.class)
            .authorizeHttpRequests(auth -> auth
                // Auth endpoints - fully public
                .requestMatchers(HttpMethod.POST, "/api/auth/register").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/admin/login").permitAll()
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers("/api/auth/**").permitAll()
                .requestMatchers("/api/test/**").permitAll()
                .requestMatchers("/error").permitAll()
                // WebSocket endpoint - public (Feature 4)
                .requestMatchers("/ws/**").permitAll()
                // Public read endpoints for auctions
                .requestMatchers(HttpMethod.GET, "/api/auctions").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/auctions/**").permitAll()
                // Public bid read endpoints
                .requestMatchers(HttpMethod.GET, "/api/bids/auction/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/bids/prediction/**").permitAll()
                // Auction mutations - role restricted
                .requestMatchers(HttpMethod.POST, "/api/auctions").hasAnyRole("SELLER", "ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/auctions/**").hasAnyRole("SELLER", "ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/auctions/**").hasAnyRole("SELLER", "ADMIN")
                // Watch endpoint - authenticated users
                .requestMatchers(HttpMethod.POST, "/api/auctions/*/watch").authenticated()
                // Reserve suggestion - authenticated
                .requestMatchers(HttpMethod.GET, "/api/auctions/reserve-suggestion").authenticated()
                // Bid placement - buyer only
                .requestMatchers(HttpMethod.POST, "/api/bids").hasAnyRole("BUYER", "ADMIN")
                // Auto-bid - buyer only (Feature 1)
                .requestMatchers("/api/autobid/**").hasAnyRole("BUYER", "ADMIN")
                // Recommendations - authenticated (Feature 7)
                .requestMatchers("/api/recommendations/**").authenticated()
                // Analytics - authenticated (Feature 10)
                .requestMatchers("/api/analytics/**").authenticated()
                // User admin endpoints
                .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/users/**").hasRole("ADMIN")
                .requestMatchers("/api/users/**").authenticated()
                // Admin stats and fraud
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                // AI read-only endpoints - public (auction detail page fetches these for all visitors)
                .requestMatchers(HttpMethod.GET, "/api/ai/predict-price/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/ai/predict-final-price/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/ai/bid-recommendation/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/ai/fraud-check/**").permitAll()
                // AI POST / authenticated endpoints still require login
                .requestMatchers(HttpMethod.POST, "/api/ai/**").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/ai/recommendations").authenticated()
                .requestMatchers(HttpMethod.GET, "/api/ai/admin-dashboard").hasRole("ADMIN")
                // Anything else requires authentication
                .anyRequest().authenticated()
            );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(List.of("http://localhost:3000"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Content-Type", "X-Requested-With", "Accept", "Origin"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
