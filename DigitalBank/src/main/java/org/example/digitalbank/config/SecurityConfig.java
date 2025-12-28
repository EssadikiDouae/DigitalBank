package org.example.digitalbank.config;

import org.example.digitalbank.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthFilter;
    private final UserDetailsService userDetailsService;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter,
                          UserDetailsService userDetailsService) {
        this.jwtAuthFilter = jwtAuthFilter;
        this.userDetailsService = userDetailsService;
    }

    @Bean
    @Order(1)
    public SecurityFilterChain h2ConsoleSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .securityMatcher("/h2-console/**")
                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                .csrf(AbstractHttpConfigurer::disable)
                .headers(headers -> headers.frameOptions(frame -> frame.disable()));

        return http.build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))

                .authorizeHttpRequests(auth -> auth

                        .requestMatchers("/api/auth/**").permitAll()
                        .requestMatchers("/api/public/**").permitAll()


                        .requestMatchers("/**/*.css", "/**/*.js", "/**/*.png", "/**/*.jpg", "/**/*.ico").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/static/**").permitAll()

                        .requestMatchers("/", "/login", "/register", "/admin-dashboard", "/user-dashboard",
                                "/clients", "/comptes", "/operations", "/client-accounts", "/account-detail").permitAll()

                        .requestMatchers(HttpMethod.GET, "/api/clients/me").authenticated()
                        .requestMatchers(HttpMethod.PUT, "/api/clients/me/profile").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/clients/for-transfer").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/clients/by-name/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/clients/by-email/**").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/clients/*/accounts").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/clients/*/comptes").authenticated()
                        .requestMatchers(HttpMethod.GET, "/api/clients/*").authenticated()

                        .requestMatchers(HttpMethod.POST, "/api/clients/with-user").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/clients").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/clients/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/clients/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/clients").hasRole("ADMIN")


                        .requestMatchers(HttpMethod.GET, "/api/stats").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/comptes/**").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/comptes/*/verser").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/comptes/*/retirer").authenticated()
                        .requestMatchers(HttpMethod.POST, "/api/comptes/courant").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/comptes/epargne").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/comptes/**").hasRole("ADMIN")

                        .requestMatchers(HttpMethod.GET, "/api/operations/**").authenticated()
                        .requestMatchers(HttpMethod.DELETE, "/api/operations/**").hasRole("ADMIN")


                        .requestMatchers(HttpMethod.POST, "/api/virement").authenticated()


                        .requestMatchers("/api/users/me/**").authenticated()


                        .anyRequest().authenticated()
                )
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authenticationProvider(authenticationProvider())
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList("http://localhost:4200"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);

        return source;
    }
}