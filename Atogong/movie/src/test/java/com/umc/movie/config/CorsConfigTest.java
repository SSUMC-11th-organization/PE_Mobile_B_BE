package com.umc.movie.config;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// 10주차 배포 전 점검: 설정으로 전달한 프론트 주소만 CORS를 통과하는지 확인.
// 운영 설정처럼 "로컬 주소,배포 주소" 형태로 전달하고, 끝의 빈 칸(값을 전달하지 않은 경우)도 함께 넣어 봄
@SpringBootTest
@AutoConfigureMockMvc
@TestPropertySource(properties = "cors.allowed-origins=http://localhost:5173,https://front.example.com,")
class CorsConfigTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("설정에 있는 프론트 주소의 사전 요청(preflight)은 허용 헤더와 함께 통과한다")
    void preflightFromAllowedOrigin() throws Exception {
        mockMvc.perform(options("/favorites")
                        .header(HttpHeaders.ORIGIN, "https://front.example.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "https://front.example.com"));
    }

    @Test
    @DisplayName("로컬 프론트 주소도 계속 허용한다")
    void preflightFromLocalOrigin() throws Exception {
        mockMvc.perform(options("/favorites")
                        .header(HttpHeaders.ORIGIN, "http://localhost:5173")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, "http://localhost:5173"));
    }

    @Test
    @DisplayName("설정에 없는 주소의 사전 요청은 403으로 거절한다")
    void preflightFromUnknownOrigin() throws Exception {
        mockMvc.perform(options("/favorites")
                        .header(HttpHeaders.ORIGIN, "https://unknown.example.com")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST"))
                .andExpect(status().isForbidden())
                .andExpect(header().doesNotExist(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN));
    }
}
