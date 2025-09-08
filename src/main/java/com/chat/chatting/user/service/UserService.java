package com.chat.chatting.user.service;

import com.chat.chatting.config.JwtProperties;
import com.chat.chatting.security.JwtUtil;
import com.chat.chatting.user.bean.LoginRequest;
import com.chat.chatting.user.bean.SignUpRequest;
import com.chat.chatting.user.controller.LoginController;
import com.chat.chatting.user.entity.User;
import com.chat.chatting.user.repository.UserRepository;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

//비지니스 로직 담당
@Service
@RequiredArgsConstructor
public class UserService {
    private static final Logger log = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private UserRepository userRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RefreshTokenService refreshTokenService;
    @Autowired
    private JwtUtil jwtUtil;

    private final JwtProperties props;


    // ✅ 회원가입
    public ResponseEntity<Map<String, Object>> signUp(SignUpRequest request){
        Map<String, Object> response = new HashMap<>();

        // 아이디 중복 검사
        if (isUsernameDuplicate(request.getUsername())) {
            return badRequest("이미 존재하는 아이디입니다.", response);
        }

        // 닉네임 중복 검사
        if (isNicknameDuplicate(request.getNickname())) {
            return badRequest("이미 존재하는 닉네임입니다.", response);
        }

        // 비밀번호 조건 검사


        // 비밀번호 암호화 후 DB에 저장
        return signUpSave(request);
    }

    // ✅ 로그인 검사
    public void loginTokens(String username, HttpServletResponse response) {

        String jti = UUID.randomUUID().toString();
        String accessToken = jwtUtil.generateAccessToken(username);
        String refreshToken = jwtUtil.generateRefreshToken(username, jti);

        // 서버 저장소에 refresh 해시값 저장
        // 🚨 Duration 문제해결. 왜 여긴 14인데 properties는 7일이냐 이러는 이유가 뭐냐.
        refreshTokenService.store(username, jti, hash(refreshToken), Duration.ofDays(14));

        // 쿠키 설정
        response.addHeader(HttpHeaders.SET_COOKIE, createCookie("accessToken", accessToken, props.ACCESS_TOKEN_EXPIRATION_SEC).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, createCookie("refreshToken", refreshToken, props.REFRESH_TOKEN_EXPIRATION_SEC).toString());

    }

    // ✅ Refresh 전달
    public ResponseEntity<Map<String, Object>> refresh(HttpServletRequest request, HttpServletResponse response) {
        String refresh = extractCookie(request, "refreshToken");
        if (refresh == null || !jwtUtil.validateToken(refresh)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String username = jwtUtil.getUsername(refresh);
        String jti = jwtUtil.getJti(refresh);

        if (!refreshTokenService.matchAndConsume(username, jti, hash(refresh))) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String newAccess = jwtUtil.generateAccessToken(username);
        String newJti = UUID.randomUUID().toString();
        String newRefresh = jwtUtil.generateRefreshToken(username, newJti);

        refreshTokenService.store(username, newJti, hash(newRefresh), Duration.ofDays(14));

        response.addHeader(HttpHeaders.SET_COOKIE, createCookie("accessToken", newAccess, props.ACCESS_TOKEN_EXPIRATION_SEC).toString());
        response.addHeader(HttpHeaders.SET_COOKIE, createCookie("refreshToken", newRefresh, props.REFRESH_TOKEN_EXPIRATION_SEC).toString());

        return ResponseEntity.ok(Map.of("success", true));
    }

    // 쿠키 빌더
    private ResponseCookie createCookie(String name, String value, int maxAgeSec) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(false)        // 배포: true
                .sameSite("None")     // 3000 ↔ 8080 도메인
                .path("/")
                .maxAge(maxAgeSec)
                .build();
    }

    // SHA-256 해시
    private String hash(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] encodedHash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(2 * encodedHash.length);
            for (byte b : encodedHash) {
                String hex = Integer.toHexString(0xff & b);
                if (hex.length() == 1) hexString.append('0');
                hexString.append(hex);
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // 쿠키 추출
    private String extractCookie(HttpServletRequest req, String name) {
        if (req.getCookies() == null) return null;
        for (Cookie c : req.getCookies()) {
            if (name.equals(c.getName())) return c.getValue();
        }
        return null;
    }

    // 아이디와 비밀번호가 일치하는 지 확인
    public boolean authenticate(String username, String rawPassword){
        return userRepository.findByUsername(username)
                            .map(user -> passwordEncoder.matches(rawPassword, user.getPassword()))
                            .orElse(false);
    }

    // 유저 아이디 꺼내기
    public User findByUsername(String username){
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not find"));
    }


    // 아이디 중복 검사 메서드
    private boolean isUsernameDuplicate(String username) {
        return userRepository.findByUsername(username).isPresent();
    }

    // 닉네임 중복 검사 메서드
    private boolean isNicknameDuplicate(String nickname) {
        return userRepository.findByNickname(nickname).isPresent();
    }

    // 비밀번호 암호화 후 DB에 계정 저장
    private ResponseEntity<Map<String, Object>> signUpSave(SignUpRequest request){
        Map<String, Object> response = new HashMap<>();

        //비밀번호 암호화
        String encodedPassword = passwordEncoder.encode(request.getPassword());

        // user엔티티 생성
        User newUser = new User();
        newUser.setUsername(request.getUsername());
        newUser.setPassword(encodedPassword);
        newUser.setNickname(request.getNickname());
        newUser.setRole("User");

        userRepository.save(newUser);

        response.put("success", true);
        response.put("message", "회원가입 성공");

        return ResponseEntity.ok(response);
    }

    // 실패 응답 공통 처리
    private ResponseEntity<Map<String, Object>> badRequest(String message, Map<String, Object> response) {
        // 실패 이유 로그 출력
        log.info(message);

        response.put("success", false);
        response.put("message", message);
        return ResponseEntity.badRequest().body(response);
    }

}
