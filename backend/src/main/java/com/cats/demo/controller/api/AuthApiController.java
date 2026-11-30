package com.cats.demo.controller.api;

import com.cats.demo.dto.LoginResponseDTO;
import com.cats.demo.record.LoginRequest;
import com.cats.demo.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthApiController {

    private final AuthService authService;

    public AuthApiController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Researcher login", description = "Validates username/password and returns a JWT for Authorization: Bearer use.")
    @PostMapping("/login")
    public LoginResponseDTO login(@RequestBody LoginRequest request) {
        return authService.login(request.username(), request.password());
    }
}
