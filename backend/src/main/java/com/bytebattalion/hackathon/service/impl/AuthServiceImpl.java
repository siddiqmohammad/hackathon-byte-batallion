package com.bytebattalion.hackathon.service.impl;

import com.bytebattalion.hackathon.dto.request.LoginRequest;
import com.bytebattalion.hackathon.dto.request.RegisterRequest;
import com.bytebattalion.hackathon.dto.response.AuthResponse;
import com.bytebattalion.hackathon.dto.response.UserResponse;
import com.bytebattalion.hackathon.entity.User;
import com.bytebattalion.hackathon.enums.Role;
import com.bytebattalion.hackathon.exception.DuplicateResourceException;
import com.bytebattalion.hackathon.repository.UserRepository;
import com.bytebattalion.hackathon.security.JwtService;
import com.bytebattalion.hackathon.security.SecurityUser;
import com.bytebattalion.hackathon.service.AuthService;
import com.bytebattalion.hackathon.notification.NotificationService;
import lombok.extern.slf4j.Slf4j;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final NotificationService notificationService;

    @Override
    public AuthResponse register(RegisterRequest request) {
        log.info("Registration attempt: email={}", request.getEmail());
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("Email is already registered: " + request.getEmail());
        }

        // Security: never allow self-registration as ADMIN or JUDGE via the public endpoint.
        Role requestedRole = request.getRole();
        Role safeRole = (requestedRole == Role.ADMIN || requestedRole == Role.JUDGE)
                ? Role.PARTICIPANT
                : requestedRole;

        User user = User.builder()
                .name(request.getName())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .collegeOrCompany(request.getCollegeOrCompany())
                .skills(request.getSkills())
                .role(safeRole != null ? safeRole : Role.PARTICIPANT)
                .build();

        user = userRepository.save(user);
        notificationService.create(user, "Welcome to Byte Battalion", "Your hackathon account was created successfully. You can now create or join a team.", "WELCOME");
        log.info("User registered: userId={}, role={}", user.getId(), user.getRole());

        log.info("Login successful: userId={}, role={}", user.getId(), user.getRole());
        SecurityUser securityUser = new SecurityUser(user);
        String token = jwtService.generateToken(securityUser, user.getId(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        log.info("Login attempt: email={}", request.getEmail());
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        User user = userRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new com.bytebattalion.hackathon.exception.ResourceNotFoundException("User not found"));

        SecurityUser securityUser = new SecurityUser(user);
        String token = jwtService.generateToken(securityUser, user.getId(), user.getRole().name());

        return AuthResponse.builder()
                .token(token)
                .userId(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .build();
    }

    @Override
    public UserResponse getCurrentUser(User user) {
        return UserResponse.from(user);
    }
}
