package io.github.asmolenkov.cloudfilestorage.config;

import io.github.asmolenkov.cloudfilestorage.security.JsonAuthenticationEntryPoint;
import io.github.asmolenkov.cloudfilestorage.security.CustomUserDetailsService;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.savedrequest.NullRequestCache;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    private final CustomUserDetailsService customUserDetailsService;
    private final JsonAuthenticationEntryPoint jsonAuthenticationEntryPoint;


    @Bean
    @Order(1)
    public SecurityFilterChain apiChain(HttpSecurity http) throws Exception {
        return http.securityMatcher("/api/**")
                   .authorizeHttpRequests(
                           auth -> auth.requestMatchers(HttpMethod.POST, "/api/auth/sign-up", "/api/auth/sign-in")
                                       .permitAll()
                                       .anyRequest()
                                       .authenticated())
                .sessionManagement(session -> {session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED);})
                   .securityContext(
                           securityContext -> securityContext.securityContextRepository(securityContextRepository()))
                   .exceptionHandling(exception -> exception.authenticationEntryPoint(jsonAuthenticationEntryPoint))
                   .logout(logout -> logout.logoutUrl("/api/auth/sign-out")
                                           .invalidateHttpSession(true)
                                           .deleteCookies("JSESSIONID")
                                           .logoutSuccessHandler((req, res, auth) -> res.setStatus(
                                                   HttpServletResponse.SC_NO_CONTENT)))
                   .requestCache(requestCache -> requestCache.requestCache(new NullRequestCache()))
                   .csrf(AbstractHttpConfigurer::disable)
                   .build();
    }

    @Bean
    @Order(2)
    public SecurityFilterChain staticChain(HttpSecurity http) throws Exception {
        return http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                   .csrf(AbstractHttpConfigurer::disable)
                   .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationProvider authenticationProvider(PasswordEncoder passwordEncoder) {
        DaoAuthenticationProvider daoAuthenticationProvider = new DaoAuthenticationProvider(customUserDetailsService);
        daoAuthenticationProvider.setPasswordEncoder(passwordEncoder);
        return daoAuthenticationProvider;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    @Bean
    public SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

}
