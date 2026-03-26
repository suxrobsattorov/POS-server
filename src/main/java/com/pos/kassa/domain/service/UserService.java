package com.pos.kassa.domain.service;

import com.pos.kassa.domain.dto.PageResponse;
import com.pos.kassa.domain.dto.UserDto;
import com.pos.kassa.domain.entity.User;
import com.pos.kassa.domain.repository.UserRepository;
import com.pos.kassa.exception.BusinessException;
import com.pos.kassa.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private static final int PIN_LENGTH = 4;
    private static final int MAX_PIN_ATTEMPTS = 100;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom secureRandom = new SecureRandom();

    /**
     * Paginated foydalanuvchilar ro'yxati.
     * Filter: role (string), search (username/fullName).
     */
    @Transactional(readOnly = true)
    public PageResponse<UserDto.Response> getAll(String roleStr, String search, Pageable pageable) {
        User.Role role = null;
        if (roleStr != null && !roleStr.isBlank()) {
            try {
                role = User.Role.valueOf(roleStr.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BusinessException("Noto'g'ri rol: " + roleStr);
            }
        }
        String searchParam = (search != null && !search.isBlank()) ? search.toLowerCase() : null;
        Page<User> page;
        if (role == null && searchParam == null) {
            page = userRepository.findAll(pageable);
        } else if (role != null && searchParam == null) {
            page = userRepository.findByRole(role, pageable);
        } else if (role == null) {
            page = userRepository.findBySearch(searchParam, pageable);
        } else {
            page = userRepository.findByRoleAndSearch(role, searchParam, pageable);
        }
        return PageResponse.of(page.map(u -> toResponse(u, null)));
    }

    /**
     * Paginatsiyasiz sodda ro'yxat — id, username, fullName, role.
     * Faqat faol foydalanuvchilar.
     */
    @Transactional(readOnly = true)
    public List<UserDto.SimpleInfo> getSimpleList() {
        return userRepository.findAll().stream()
                .filter(u -> Boolean.TRUE.equals(u.getIsActive()))
                .map(u -> UserDto.SimpleInfo.builder()
                        .id(u.getId())
                        .username(u.getUsername())
                        .fullName(u.getFullName())
                        .role(u.getRole().name())
                        .build())
                .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public UserDto.Response getById(Long id) {
        return toResponse(findUserById(id), null);
    }

    /**
     * Yangi foydalanuvchi yaratish.
     * PIN ko'rsatilmasa — avtomatik generatsiya qilinadi.
     */
    @Transactional
    public UserDto.Response create(UserDto.CreateRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            throw new BusinessException("Bu username allaqachon band: " + request.getUsername());
        }

        User.Role role = resolveRole(request.getRole(), User.Role.CASHIER);

        String plainPin;
        String hashedPin;

        if (request.getPin() != null && !request.getPin().isBlank()) {
            validatePinFormat(request.getPin());
            plainPin = request.getPin();
            hashedPin = passwordEncoder.encode(request.getPin());
        } else {
            plainPin = generateUniquePin();
            hashedPin = passwordEncoder.encode(plainPin);
        }

        User user = User.builder()
                .username(request.getUsername())
                .passwordHash(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName() != null ? request.getFullName() : request.getUsername())
                .role(role)
                .pinCode(hashedPin)
                .pinCodePlain(plainPin)
                .isActive(true)
                .build();

        User saved = userRepository.save(user);
        log.info("User created: id={}, username={}, role={}", saved.getId(), saved.getUsername(), saved.getRole());
        return toResponse(saved, plainPin);
    }

    /** Foydalanuvchini yangilash — faqat null bo'lmagan maydonlar. */
    @Transactional
    public UserDto.Response update(Long id, UserDto.UpdateRequest request) {
        User user = findUserById(id);

        if (request.getFullName() != null && !request.getFullName().isBlank()) {
            user.setFullName(request.getFullName());
        }

        if (request.getPassword() != null && !request.getPassword().isBlank()) {
            user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
        }

        if (request.getRole() != null && !request.getRole().isBlank()) {
            user.setRole(resolveRole(request.getRole(), user.getRole()));
        }

        if (request.getPin() != null && !request.getPin().isBlank()) {
            validatePinFormat(request.getPin());
            user.setPinCode(passwordEncoder.encode(request.getPin()));
            user.setPinCodePlain(request.getPin());
        }

        if (request.getActive() != null) {
            user.setIsActive(request.getActive());
        }

        User saved = userRepository.save(user);
        log.info("User updated: id={}, username={}", saved.getId(), saved.getUsername());
        return toResponse(saved, null);
    }

    /**
     * Soft delete — isActive = false.
     * Foydalanuvchi o'zini o'chirishga harakat qilsa — 400.
     */
    @Transactional
    public void delete(Long id) {
        String currentUsername = SecurityContextHolder.getContext().getAuthentication().getName();
        User user = findUserById(id);

        if (user.getUsername().equals(currentUsername)) {
            throw new BusinessException("O'zingizni o'chira olmaysiz");
        }

        user.setIsActive(false);
        userRepository.save(user);
        log.info("User deactivated: id={}, username={}", id, user.getUsername());
    }

    /** isActive flagini almashtirish. */
    @Transactional
    public UserDto.Response toggleActive(Long id) {
        User user = findUserById(id);
        user.setIsActive(!Boolean.TRUE.equals(user.getIsActive()));
        User saved = userRepository.save(user);
        log.info("User toggled: id={}, isActive={}", saved.getId(), saved.getIsActive());
        return toResponse(saved, null);
    }

    /** PIN kodni yangilash. */
    @Transactional
    public void updatePin(Long id, String newPin) {
        validatePinFormat(newPin);
        User user = findUserById(id);
        user.setPinCode(passwordEncoder.encode(newPin));
        user.setPinCodePlain(newPin);
        userRepository.save(user);
        log.info("PIN updated for user id={}", id);
    }

    // -------------------------------------------------------------------------
    // Private helpers
    // -------------------------------------------------------------------------

    private User findUserById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User", id));
    }

    private String generateUniquePin() {
        List<User> allUsers = userRepository.findAll();

        for (int attempt = 0; attempt < MAX_PIN_ATTEMPTS; attempt++) {
            String candidate = String.format("%04d", secureRandom.nextInt(10_000));

            boolean collision = allUsers.stream()
                    .filter(u -> u.getPinCode() != null)
                    .anyMatch(u -> passwordEncoder.matches(candidate, u.getPinCode()));

            if (!collision) {
                return candidate;
            }
        }

        throw new BusinessException("Unikal PIN yaratib bo'lmadi. " + MAX_PIN_ATTEMPTS + " urinishdan keyin ham bo'sh PIN topilmadi.");
    }

    private void validatePinFormat(String pin) {
        if (!pin.matches("\\d{4}")) {
            throw new BusinessException("PIN faqat 4 ta raqamdan iborat bo'lishi kerak");
        }
    }

    private User.Role resolveRole(String roleStr, User.Role fallback) {
        if (roleStr == null || roleStr.isBlank()) {
            return fallback;
        }
        try {
            return User.Role.valueOf(roleStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Noto'g'ri rol: " + roleStr +
                    ". Qabul qilinadigan: SUPER_ADMIN, ADMIN, MANAGER, CASHIER");
        }
    }

    private UserDto.Response toResponse(User user, String plainPin) {
        return UserDto.Response.builder()
                .id(user.getId())
                .username(user.getUsername())
                .fullName(user.getFullName())
                .role(user.getRole() != null ? user.getRole().name() : null)
                .isActive(user.getIsActive())
                .hasPin(user.getPinCode() != null)
                .generatedPin(plainPin)
                .pinCodePlain(user.getPinCodePlain())
                .createdAt(user.getCreatedAt())
                .updatedAt(user.getUpdatedAt())
                .build();
    }
}
