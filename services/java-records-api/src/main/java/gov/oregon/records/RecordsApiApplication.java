package gov.oregon.records;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Oregon Public Records API — entry point.
 *
 * INTENTIONALLY VULNERABLE DEMO APPLICATION. See repository README.
 * Part of the Oregon Civic Insights analytics layer.
 */
@SpringBootApplication
public class RecordsApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(RecordsApiApplication.class, args);
    }

    /**
     * Permissive security configuration so the demo endpoints are reachable.
     * spring-security 5.5.6 on the classpath carries CVE-2022-22978.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf().disable()
            .authorizeRequests()
                .antMatchers("/api/records/**", "/api/records/health").permitAll()
                .anyRequest().permitAll();
        return http.build();
    }
}
