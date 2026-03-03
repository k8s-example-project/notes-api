package shgo.k8s.example.notes_api.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import shgo.k8s.example.notes_api.security.User;

import java.util.List;
import java.util.Map;

/**
 * Spring Security configuration for the Notes API application.
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ROLE_USER = "USER";

    @Value("${frontend.url}")
    private String frontendUrl;

    /**
     * Configures the HTTP security filter chain, including basic authentication
     * and access rules for the API and documentation endpoints.
     *
     * @param http HTTP security configuration
     * @return configured {@link SecurityFilterChain}
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .cors(Customizer.withDefaults())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    /**
     * Creates an in-memory {@link UserDetailsService} with a fixed set of demo users.
     * <p>
     * Used for demo purposes only. In a real application, you would use a persistent user store.
     *
     * @return user details service backed by an in-memory map of users
     */
    @Bean
    public UserDetailsService userDetailsService() {
        User user1 = new User("user-1", "gleb", "{bcrypt}$2a$12$aBGnm2dnD/TN5F69t6387.KhO9RbgexLOe6WU55s6jO1A0MTiyrp2", List.of(ROLE_USER));
        User user2 = new User("user-2", "test", "{bcrypt}$2a$12$1eHi1Eu04APhDf46C2LC6OvTdLURVtiBqFkvAmRim6aMsPcDAwNeS", List.of(ROLE_USER));
        Map<String, User> users = Map.of(user1.getUsername(), user1, user2.getUsername(), user2);

        return username -> users.getOrDefault(username, null);
    }

    /**
     * CORS configuration source for Spring Security.
     * Required so that preflight (OPTIONS) requests get CORS headers; without this bean
     * only MVC CORS applies and the security chain can block preflight. 
     * Should be disabled in production.
     * 
     * @return CORS configuration source
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of(frontendUrl));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
