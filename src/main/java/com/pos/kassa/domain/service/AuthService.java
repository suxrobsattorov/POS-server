package com.pos.kassa.domain.service;

import com.pos.kassa.domain.dto.AuthDto;
import com.pos.kassa.domain.dto.UserDto;
import com.pos.kassa.domain.entity.User;
import com.pos.kassa.domain.repository.UserRepository;
import com.pos.kassa.exception.BusinessException;
import com.pos.kassa.exception.ResourceNotFoundException;
import com.pos.kassa.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.concurrent.TimeUnit;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider tokenProvider;
    private final UserRepository userRepository;
    private final RedisTemplate<String, String> redisTemplate;
    private final PasswordEncoder passwordEncoder;

    /** Username + parol bilan autentifikatsiya. */
    public AuthDto.AuthResponse login(AuthDto.LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = (User) auth.getPrincipal();
        log.info("User logged in: {}", user.getUsername());
        return buildAuthResponse(user);
    }

    /** PIN bilan autentifikatsiya. */
    public AuthDto.AuthResponse pinLogin(AuthDto.PinLoginRequest request) {
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("Foydalanuvchi topilmadi"));

        if (user.getPinCode() == null || !passwordEncoder.matches(request.getPin(), user.getPinCode())) {
            throw new BusinessException("PIN noto'g'ri");
        }

        if (!user.isEnabled()) {
            throw new BusinessException("Foydalanuvchi faol emas");
        }

        log.info("User PIN login: {}", user.getUsername());
        return buildAuthResponse(user);
    }

    /** Refresh token bilan yangi token juftligi olish. */
    public AuthDto.AuthResponse refresh(AuthDto.RefreshRequest request) {
        String refreshToken = request.getRefreshToken();

        if (!tokenProvider.validateToken(refreshToken)) {
            throw new BusinessException("Refresh token yaroqsiz");
        }

        Boolean isBlacklisted = redisTemplate.hasKey("blacklist:" + refreshToken);
        if (Boolean.TRUE.equals(isBlacklisted)) {
            throw new BusinessException("Token bekor qilingan");
        }

        String username = tokenProvider.getUsernameFromToken(refreshToken);
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Foydalanuvchi topilmadi"));

        return buildAuthResponse(user);
    }

    /** Access token-ni blacklist-ga qo'shish (logout). */
    public void logout(String token) {
        if (tokenProvider.validateToken(token)) {
            long expiry = tokenProvider.getExpirationFromToken(token).getTime() - System.currentTimeMillis();
            if (expiry > 0) {
                redisTemplate.opsForValue().set("blacklist:" + token, "1", expiry, TimeUnit.MILLISECONDS);
            }
        }
        log.info("User logged out");
    }

    /** SecurityContext-dan joriy foydalanuvchi ma'lumotlarini qaytarish. */
    public UserDto.Response getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException("Foydalanuvchi topilmadi"));

        return UserDto.Response.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .isActive(user.getIsActive())
                .hasPin(user.getPinCode() != null)
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }

    private AuthDto.AuthResponse buildAuthResponse(User user) {
        String accessToken = tokenProvider.generateAccessToken(user.getUsername(), user.getRole().name());
        String refreshToken = tokenProvider.generateRefreshToken(user.getUsername());

        redisTemplate.opsForValue().set(
                "refresh:" + user.getUsername(),
                refreshToken,
                tokenProvider.getRefreshTokenExpiry(),
                TimeUnit.MILLISECONDS
        );

        return AuthDto.AuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .tokenType("Bearer")
                .user(AuthDto.AuthResponse.UserInfo.builder()
                        .id(user.getId())
                        .username(user.getUsername())
                        .fullName(user.getFullName())
                        .role(user.getRole())
                        .hasPin(user.getPinCode() != null)
                        .build())
                .build();
    }
}
