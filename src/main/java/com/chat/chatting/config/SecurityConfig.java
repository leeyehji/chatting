package com.chat.chatting.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;

@Configuration
public class SecurityConfig {
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable())  // API용, CSRF 비활성
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // preflight 허용
                        .requestMatchers("/api/login", "/api/signUp").permitAll()
                        .requestMatchers("/ws/**").permitAll()   // ✅ WebSocket 연결 허용
                        .anyRequest().authenticated()
                )
                //corsConfigurationSource의        configuration.setAllowCredentials(true); // ✅ 쿠키/세션 허용 로 해결된듯
                .cors(cors -> cors.configurationSource(corsConfigurationSource())) // ✅ Security에서 CORS 적용
                .formLogin(login -> login.disable())
                .httpBasic(httpBasic -> httpBasic.disable()); // ✅ Basic Auth도 비활성화

        return http.build();
    }


//    @Bean
//    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
//        http
//                .cors(Customizer.withDefaults()) // WebMvcConfigurer CORS 허용
////                .requiresChannel(channel -> channel
////                        .anyRequest().requiresSecure()  // HTTP → HTTPS 강제
////                )
//                .csrf(csrf -> csrf.disable()) // CSRF 비활성화 (API용. 브라우저 기반 폼 로그인 쓰면 활성화 필요)
//                .authorizeHttpRequests(auth -> auth
//                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll() // preflight 허용
//                        .requestMatchers("/api/login"
//                                        ,"/api/signUp").permitAll()// 로그인 API 인증 없이 허용
//                        .requestMatchers("/api/**").authenticated() // /api/** 인증 필요
////                        .anyRequest().permitAll() // 나머지는 허용
//                )
//                .formLogin(login -> login.disable()); // ✅ form 로그인 필터 제거
//
//        return http.build();
//    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService users() {
        UserDetails user = User.withUsername("user1")
//                .password("{noop}password1")//비밀번호 인코딩 미사용
                .password(passwordEncoder().encode("password1")) // bcrypt 적용
                .roles("USER")//유저 권한 설정
                .build();//객체 생성 및 저장
        return new InMemoryUserDetailsManager(user);
    }

    //Spring Security 레벨에서 CORS를 처리
    //CSRF, 인증, 세션, JWT ,쿠키 등 사용 시 필수
    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(
                Arrays.asList("https://localhost:3000")
        );
        configuration.setAllowedMethods(Arrays.asList("GET","POST","PUT","DELETE","OPTIONS"));
        configuration.setAllowCredentials(true); // ✅ 쿠키/세션 허용
        configuration.setAllowedHeaders(Arrays.asList("Authorization", "Cache-Control", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

}