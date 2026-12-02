package com.cats.demo.service;

import com.cats.demo.dto.LoginResponseDTO;
import com.cats.demo.entity.Researcher;
import com.cats.demo.repository.ResearcherRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.server.ResponseStatusException;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private ResearcherRepository researcherRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtService jwtService;

    @InjectMocks
    private AuthService authService;

    @Test
    void login_withCorrectPassword_returnsTokenAndFullName() {
        Researcher researcher = new Researcher("Researcher1", "Mia Carter", "hashed");
        when(researcherRepository.findByUsername("Researcher1")).thenReturn(researcher);
        when(passwordEncoder.matches("secret", "hashed")).thenReturn(true);
        when(jwtService.generateToken(researcher)).thenReturn("jwt-token");

        LoginResponseDTO result = authService.login("Researcher1", "secret");

        assertThat(result.getToken()).isEqualTo("jwt-token");
        assertThat(result.getUsername()).isEqualTo("Researcher1");
        assertThat(result.getFullName()).isEqualTo("Mia Carter");
    }

    @Test
    void login_withWrongPassword_throwsUnauthorized() {
        Researcher researcher = new Researcher("Researcher1", "Mia Carter", "hashed");
        when(researcherRepository.findByUsername("Researcher1")).thenReturn(researcher);
        when(passwordEncoder.matches("wrong", "hashed")).thenReturn(false);

        assertThatThrownBy(() -> authService.login("Researcher1", "wrong"))
                .asInstanceOf(org.assertj.core.api.InstanceOfAssertFactories.type(ResponseStatusException.class))
                .extracting(ResponseStatusException::getStatusCode)
                .isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void login_withUnknownUsername_throwsUnauthorized() {
        when(researcherRepository.findByUsername("Ghost")).thenReturn(null);

        assertThatThrownBy(() -> authService.login("Ghost", "whatever"))
                .isInstanceOf(ResponseStatusException.class);
    }

    @Test
    void resolve_withValidToken_returnsResearcher() {
        Researcher researcher = new Researcher("Researcher1", "Mia Carter", "hashed");
        when(jwtService.extractUsername("jwt-token")).thenReturn(Optional.of("Researcher1"));
        when(researcherRepository.findByUsername("Researcher1")).thenReturn(researcher);

        assertThat(authService.resolve("jwt-token")).contains(researcher);
    }

    @Test
    void resolve_withInvalidToken_returnsEmpty() {
        when(jwtService.extractUsername("bad-token")).thenReturn(Optional.empty());

        assertThat(authService.resolve("bad-token")).isEmpty();
    }
}
