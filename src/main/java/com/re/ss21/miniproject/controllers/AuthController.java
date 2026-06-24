package com.re.ss21.miniproject.controllers;

import com.re.ss21.miniproject.models.dtos.req.LoginReq;
import com.re.ss21.miniproject.models.dtos.req.RegisterReq;
import com.re.ss21.miniproject.models.dtos.req.TokenRefreshRequest;
import com.re.ss21.miniproject.models.dtos.res.TokenRefreshResponse;
import com.re.ss21.miniproject.models.dtos.wrapper.DataRes;
import com.re.ss21.miniproject.models.services.IAuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {
    private final IAuthService authService;

    @PostMapping("/login")
    public ResponseEntity<?> handleLogin(@Valid @RequestBody LoginReq req) {
        return ResponseEntity.status(HttpStatus.OK).body(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(authService.login(req))
                        .build()
        );
    }

    @PostMapping("/register")
    public ResponseEntity<?> handleRegister(@Valid @RequestBody RegisterReq req) {
        authService.register(req);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                DataRes.builder()
                        .status(HttpStatus.CREATED)
                        .code(201)
                        .data("Register successfully")
                        .build()
        );
    }

    @PostMapping("/refresh-token")
    public ResponseEntity<?> handleRefreshToken(@Valid @RequestBody TokenRefreshRequest req) {
        TokenRefreshResponse response = authService.refreshToken(req);
        return ResponseEntity.status(HttpStatus.OK).body(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data(response)
                        .build()
        );
    }

    @PostMapping("/logout")
    public ResponseEntity<?> handleLogout() {
        authService.logout();
        return ResponseEntity.status(HttpStatus.OK).body(
                DataRes.builder()
                        .status(HttpStatus.OK)
                        .code(200)
                        .data("Logged out successfully")
                        .build()
        );
    }
}