package shgo.k8s.example.notes_api.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private static final String ROLE_USER = "USER";

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .anyRequest().authenticated())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    /**
     * Used for demo purposes only. In a real application, you would use a database to store users.
     */
    @Bean
    public UserDetailsService userDetailsService() {
        User user1 = new User("user-1", "gleb", "{bcrypt}$2a$12$aBGnm2dnD/TN5F69t6387.KhO9RbgexLOe6WU55s6jO1A0MTiyrp2", List.of(ROLE_USER));
        User user2 = new User("user-2", "test", "{bcrypt}$2a$12$1eHi1Eu04APhDf46C2LC6OvTdLURVtiBqFkvAmRim6aMsPcDAwNeS", List.of(ROLE_USER));
        return new InMemoryUserDetailsManager(user1, user2);
    }
}
