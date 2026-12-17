package com.umc.movie.config;

import com.umc.movie.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.util.List;

@Configuration
public class WebConfig implements WebMvcConfigurer {

    private final AuthInterceptor authInterceptor;
    private final String[] allowedOrigins;

    // 10주차: 허용할 출처를 코드에 고정하지 않고 설정(cors.allowed-origins)에서 읽음.
    // 값이 없는 환경(로컬·테스트)에서는 5주차의 로컬 프론트 주소만 허용
    public WebConfig(
            AuthInterceptor authInterceptor,
            @Value("${cors.allowed-origins:http://localhost:5173}") List<String> allowedOrigins
    ) {
        this.authInterceptor = authInterceptor;
        // 쉼표로 나눈 목록에서 빈 칸은 버림 (FRONTEND_ORIGIN을 전달하지 않은 경우)
        this.allowedOrigins = allowedOrigins.stream()
                .map(String::trim)
                .filter(origin -> !origin.isEmpty())
                .toArray(String[]::new);
    }

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**") // 모든 경로에 대해
                .allowedOrigins(allowedOrigins) // 이 출처에서 오는 요청만 허용
                .allowedMethods("GET", "POST", "PATCH", "DELETE")
                .allowedHeaders("*");
    }

    // 7주차: 전부 잠그고, 로그인 없이 써야 하는 경로만 열어둠 (새 API를 깜빡해도 잠긴 채로 남도록)
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/**")
                .excludePathPatterns(
                        "/auth/**",              // 로그인
                        "/members",              // 회원가입 (POST /members)
                        "/members/nickname/**",  // 닉네임 중복 체크
                        "/members/email/**",     // 이메일 중복 체크
                        "/members/*/ratings",    // 유저별 평점 조회 (누구나 볼 수 있는 목록)
                        "/error",                // 스프링이 내부적으로 쓰는 경로
                        // 9주차: 문서 페이지는 로그인 전에도 봐야 하므로 예외로 열어둠
                        "/swagger-ui.html",      // Swagger UI로 보내주는 주소
                        "/swagger-ui/**",        // Swagger UI 화면 (위 주소가 /swagger-ui/index.html로 다시 보냄)
                        "/v3/api-docs/**"        // Swagger UI가 읽어가는 API 문서(JSON)
                );
    }
}
