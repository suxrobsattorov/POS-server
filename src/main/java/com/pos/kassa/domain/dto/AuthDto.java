package com.pos.kassa.domain.dto;

import com.pos.kassa.domain.entity.User;
import jakarta.validation.constraints.NotBlank;
import lombok.Builder;
import lombok.Data;

public class AuthDto {

    @Data
    public static class LoginRequest {
        @NotBlank(message = "Username talab qilinadi")
        private String username;
        @NotBlank(message = "Parol talab qilinadi")
        private String password;
    }

    @Data
    public static class PinLoginRequest {
        @NotBlank(message = "Username talab qilinadi")
        private String username;
        @NotBlank(message = "PIN talab qilinadi")
        private String pin;
    }

    @Data
    public static class RefreshRequest {
        @NotBlank(message = "Refresh token talab qilinadi")
        private String refreshToken;
    }

    @Builder @Data
    public static class AuthResponse {
        private String accessToken;
        private String refreshToken;
        private String tokenType;
        private UserInfo user;

        @Builder @Data
        public static class UserInfo {
            private Long id;
            private String username;
            private String fullName;
            private User.Role role;
            private boolean hasPin;
        }
    }
}
