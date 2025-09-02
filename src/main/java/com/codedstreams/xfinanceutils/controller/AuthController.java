package com.codedstreams.xfinanceutils.controller;

import com.codedstreams.xfinanceutils.dto.request.LoginRequestDto;
import com.codedstreams.xfinanceutils.dto.request.UserRegistrationRequest;
import com.codedstreams.xfinanceutils.dto.response.ApiResponse;
import com.codedstreams.xfinanceutils.dto.response.UserResponse;
import com.codedstreams.xfinanceutils.entity.User;
import com.codedstreams.xfinanceutils.security.JwtUtils;
import com.codedstreams.xfinanceutils.service.PaymentService;
import com.codedstreams.xfinanceutils.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
@Slf4j
@Tag(name = "Authentication", description = "User authentication and registration")
public class AuthController {

    private final UserService userService;
    private final PaymentService paymentService;
    private final AuthenticationManager authenticationManager;
    private final JwtUtils jwtUtils;

    @PostMapping("/register")
    @Operation(summary = "Register new user", description = "Create a new user account with selected plan")
    public ResponseEntity<ApiResponse<UserResponse>> registerUser(@Valid @RequestBody UserRegistrationRequest request) {
        ApiResponse<UserResponse> response = userService.registerUser(request);

        // Process initial payment asynchronously
        User user = userService.findByEmail(request.getEmail());
        paymentService.processPayment(user.getId(), user.getPlan().getName(), user.getPlan().getPrice());

        return ResponseEntity.ok(response);
    }

    @PostMapping("/login")
    @Operation(summary = "User login", description = "Authenticate user and return JWT token")
    public ResponseEntity<ApiResponse<Map<String, Object>>> login(@Valid @RequestBody LoginRequestDto request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword()));

        User user = userService.findByEmail(request.getEmail());
        String jwt = jwtUtils.generateJwtToken(user.getEmail(), user.getId());

        Map<String, Object> responseData = new HashMap<>();
        responseData.put("token", jwt);
        responseData.put("type", "Bearer");
        responseData.put("user", UserResponse.builder()
                .id(user.getId())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .companyName(user.getCompanyName())
                .planName(user.getPlan().getName())
                .status(user.getStatus().toString())
                .createdAt(user.getCreatedAt())
                .build());

        ApiResponse<Map<String, Object>> response = ApiResponse.<Map<String, Object>>builder()
                .success(true)
                .message("Login successful")
                .data(responseData)
                .timestamp(LocalDateTime.now())
                .build();

        return ResponseEntity.ok(response);
    }
}
