package com.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    //Spring MVC 레벨에서 CORS를 처리
    //@RestController나 일반 MVC 컨트롤러에서 오는 요청을 대상
    //Spring Security 필터를 거치지 않는 단순 MVC 요청
    @Override
    public void addCorsMappings(CorsRegistry registry){
        registry.addMapping("/**")
                .allowedOrigins("https://localhost:3000") // 반드시 정확히
                .allowedMethods("GET","POST","PUT","DELETE","OPTIONS")//브라우저가 예비요청을 보내는 PreFlight, 예비요청의 HTTP 메서드 = OPTIONS.
                .maxAge(600)
                .allowCredentials(true); // 쿠키/세션 공유 시 필수
    }


}
