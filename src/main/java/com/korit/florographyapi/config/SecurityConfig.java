package com.korit.florographyapi.config;

import com.korit.florographyapi.security.CustomAuthorizationRequestResolver;
import com.korit.florographyapi.security.CustomOAuth2UserService;
import com.korit.florographyapi.security.Jwt.JwtFilter;
import com.korit.florographyapi.security.OAuth2LoginSuccessHandler;
import com.korit.florographyapi.security.RestAuthEntryPoint;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtFilter jwtFilter;
    private final CustomOAuth2UserService customOAuth2UserService;
    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;
    private final RestAuthEntryPoint restAuthEntryPoint;
    private final ClientRegistrationRepository clientRegistrationRepository;

    @Value("${client.url}")
    private String clientUrl;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) {
        http.csrf(csrf -> csrf.disable());
        http.cors(cors -> Customizer.withDefaults());
        http.sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
        http.formLogin(fromLogin -> fromLogin.disable());
        http.httpBasic(httpBasic -> httpBasic.disable());

        http.exceptionHandling(ex -> {
                ex.defaultAuthenticationEntryPointFor(
                                        restAuthEntryPoint,
                                        request -> request.getRequestURI().startsWith("/api")
                                );
                ex.authenticationEntryPoint(restAuthEntryPoint);
            }
        );

        http.addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        http.oauth2Login(oauth2 -> oauth2
                .authorizationEndpoint(auth -> auth
                        .authorizationRequestResolver(
                                new CustomAuthorizationRequestResolver(clientRegistrationRepository)
                        )
                )
                .userInfoEndpoint(ui -> ui.userService(customOAuth2UserService))
                .successHandler(oAuth2LoginSuccessHandler)
        );

        http.authorizeHttpRequests(req -> {
            req.requestMatchers("/", "/login", "/login/**", "/oauth2/**", "/abc/**", "/error", "/error/**").permitAll();
            req.requestMatchers("/swagger-ui/**", "/v3/api-docs/**", "/api/auth/**", "/api/images/**").permitAll();

//            req.requestMatchers("/api/shareboard/**").permitAll(); //토큰을 없이 인증위해서

            req.requestMatchers("/api/shareboard", "/api/shareboard/", "/api/shareboard/**").permitAll();// shareboard 토큰없이 확인하기 위해 넣은것임

//            req.requestMatchers("/api/heartletter", "/api/heartletter/", "/api/heartletter/**").permitAll();// heartletter 토큰없이 확인하기 위해 넣은것임
            req.requestMatchers("/api/mood", "/api/seedrecord", "/api/seedrecord/**").permitAll();

            req.anyRequest().authenticated();
        });

        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration corsConfiguration = new CorsConfiguration();
        corsConfiguration.setAllowedOrigins(List.of(clientUrl));
        corsConfiguration.setAllowedMethods(List.of("POST", "GET", "PUT", "PATCH", "DELETE", "OPTIONS"));
        corsConfiguration.setAllowedHeaders(List.of("Authorization", "Content-Type", "X-Dev-Token"));
        corsConfiguration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", corsConfiguration);
        return source;
    }

}
