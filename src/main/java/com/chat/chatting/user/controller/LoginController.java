package com.chat.chatting.user.controller;

import com.chat.chatting.security.JwtUtil;
import com.chat.chatting.user.bean.LoginRequest;
import com.chat.chatting.user.bean.SignUpRequest;
import com.chat.chatting.user.service.RefreshTokenService;
import com.chat.chatting.user.service.UserService;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import org.slf4j.Logger;

//3000포트와 8080포트 간 연결 허가
@CrossOrigin(origins="https://localhost:3000")
//정보전달을 위한 작업(Http 관련 작업)만 진행. 페이지 이동은 프론트.
@RestController
@RequestMapping("/api")
public class LoginController {

    private static final Logger log = LoggerFactory.getLogger(LoginController.class);
    @Autowired
    private UserService userService;
    @Autowired
    private RefreshTokenService refreshTokenService;
    @Autowired
    private JwtUtil jwtUtil;

    //로그인 검사
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request, HttpServletResponse response){

        //아이디와 비밀번호가 일치하는 지 확인
        boolean authenticated = userService.authenticate(request.getUsername(), request.getPassword());
        System.out.println("로그인 시도: " + request.getUsername() + " -> " + authenticated);

        if(!authenticated) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("success", false,
                            "message", "아이디 또는 비밀번호가 틀렸습니다."));
        }

        userService.loginTokens(request.getUsername(), response);

        return ResponseEntity.ok(Map.of(
                "success", true,
                "nickname", userService.findByUsername(request.getUsername()).getNickname()
        ));
    }

    //회원가입
    @PostMapping("/signUp")
    public ResponseEntity<Map<String, Object>> signUp(@RequestBody SignUpRequest request) {
        //로그 출력
        log.info("회원가입 시도: username={}, password={}, nickname={}", request.getUsername(), request.getPassword(), request.getNickname());

        return userService.signUp(request);
    }

    // refreshToken 헤더에 전달
    @PostMapping("/auth/refresh")
    public ResponseEntity<?> refresh(HttpServletRequest request, HttpServletResponse response) {
        return userService.refresh(request, response);
    }

}
