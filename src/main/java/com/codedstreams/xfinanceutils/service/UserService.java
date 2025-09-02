package com.codedstreams.xfinanceutils.service;

import com.codedstreams.xfinanceutils.dto.request.UserRegistrationRequest;
import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.dto.response.UserResponse;
import com.codedstreams.xfinanceutils.entity.Plan;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.exception.BadRequestException;
import com.codedstreams.xfinanceutils.exception.ResourceNotFoundException;
import com.codedstreams.xfinanceutils.repository.PlanRepository;
import com.codedstreams.xfinanceutils.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final PlanRepository planRepository;
    private final PasswordEncoder passwordEncoder;
    private final NotificationService notificationService;

    @Transactional
    public ApiResponse<UserResponse> registerUser(UserRegistrationRequest request) {
        log.info("Registering new user: {}", request.getEmail());

        // Check if email already exists
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new BadRequestException("Email already exists: " + request.getEmail());
        }

        // Find the plan
        Plan plan = planRepository.findByNameIgnoreCase(request.getPlanName())
                .orElseThrow(() -> new ResourceNotFoundException("Plan not found: " + request.getPlanName()));

        // Create new user
        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .companyName(request.getCompanyName())
                .status(User.UserStatus.ACTIVE)
                .plan(plan)
                .build();

        User savedUser = userRepository.save(user);

        // Send welcome notification
        //notificationService.sendWelcomeEmail(savedUser);

        UserResponse userResponse = UserResponse.builder()
                .id(savedUser.getId())
                .email(savedUser.getEmail())
                .firstName(savedUser.getFirstName())
                .lastName(savedUser.getLastName())
                .companyName(savedUser.getCompanyName())
                .planName(savedUser.getPlan().getName())
                .status(savedUser.getStatus().toString())
                .createdAt(savedUser.getCreatedAt())
                .build();

        log.info("User registered successfully: {}", savedUser.getEmail());

        return ApiResponse.<UserResponse>builder()
                .success(true)
                .message("User registered successfully")
                .data(userResponse)
                .timestamp(LocalDateTime.now())
                .build();
    }

    public User findByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User not found: " + email));
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
