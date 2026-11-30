package com.cats.demo.service;

import com.cats.demo.dto.LoginResponseDTO;
import com.cats.demo.entity.Researcher;
import com.cats.demo.repository.ResearcherRepository;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

@Service
public class AuthService {

    private final ResearcherRepository researcherRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    public AuthService(ResearcherRepository researcherRepository, PasswordEncoder passwordEncoder, JwtService jwtService) {
        this.researcherRepository = researcherRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
    }

    /** Throws 401 on an unknown username or a wrong password - caught by GlobalExceptionHandler. */
    public LoginResponseDTO login(String username, String password) {
        Researcher researcher = researcherRepository.findByUsername(username);
        if (researcher == null || !passwordEncoder.matches(password, researcher.getPasswordHash())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid username or password");
        }
        String token = jwtService.generateToken(researcher);
        return new LoginResponseDTO(token, researcher.getUsername(), researcher.getFullName());
    }

    /** Resolves a bearer/cookie token back to its Researcher, or empty if missing/invalid/unknown. */
    public Optional<Researcher> resolve(String token) {
        if (token == null || token.isBlank()) {
            return Optional.empty();
        }
        return jwtService.extractUsername(token)
                .map(researcherRepository::findByUsername);
    }
}
