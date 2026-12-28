
package com.healthcare.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

import com.healthcare.backend.security.JwtAuthenticationFilter;
import com.healthcare.backend.security.JwtUtil;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {
	
	@Bean
	public CorsConfigurationSource corsConfigurationSource() {

	    CorsConfiguration configuration = new CorsConfiguration();

	    configuration.setAllowedOrigins(
        java.util.List.of(
        "https://healthcare-frontend-taupe.vercel.app",
        "https://healthcareplus-app.vercel.app"
    )
);

	    configuration.setAllowedMethods(
	        java.util.List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
	    );

	    configuration.setAllowedHeaders(
	        java.util.List.of("*")
	    );

	    configuration.setAllowCredentials(true);

	    UrlBasedCorsConfigurationSource source =
	        new UrlBasedCorsConfigurationSource();

	    source.registerCorsConfiguration("/**", configuration);

	    return source;
	}

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            JwtUtil jwtUtil) throws Exception {

        JwtAuthenticationFilter jwtFilter =
                new JwtAuthenticationFilter(jwtUtil);

        http
            .csrf(csrf -> csrf.disable())

            .cors(cors -> {})

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // CORS requests
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

                // Public login and registration
                .requestMatchers(HttpMethod.POST,
                        "/api/auth/login",
                        "/api/admin/login",
                        "/api/patients/register"
                ).permitAll()
                
                

                // Public doctor listing
                .requestMatchers(HttpMethod.GET, "/api/doctors/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/contact/messages").permitAll()
                .requestMatchers(HttpMethod.GET, "/api/contact/messages").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/contact/messages/**").hasRole("ADMIN")

                // Patient APIs: Admin only
                .requestMatchers("/api/patients/**").hasRole("ADMIN")

                // Doctor management: Admin only
                .requestMatchers(HttpMethod.POST, "/api/doctors/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.PUT, "/api/doctors/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/api/doctors/**").hasRole("ADMIN")

                // Patient appointment APIs
                .requestMatchers(HttpMethod.POST, "/api/appointments/book").hasRole("PATIENT")
                .requestMatchers(HttpMethod.GET, "/api/appointments/patient/**").hasRole("PATIENT")
                .requestMatchers(HttpMethod.DELETE, "/api/appointments/patient/me/**").hasRole("PATIENT")

                // Admin appointment management
                .requestMatchers("/api/appointments/**").hasRole("ADMIN")

                
             // All other requests require authentication
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}
