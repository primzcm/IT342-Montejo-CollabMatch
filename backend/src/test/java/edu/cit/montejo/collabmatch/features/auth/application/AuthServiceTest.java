package edu.cit.montejo.collabmatch.features.auth.application;

import edu.cit.montejo.collabmatch.features.auth.domain.RefreshToken;
import edu.cit.montejo.collabmatch.features.auth.dto.AuthResponse;
import edu.cit.montejo.collabmatch.features.auth.dto.LoginRequest;
import edu.cit.montejo.collabmatch.features.auth.dto.RegisterRequest;
import edu.cit.montejo.collabmatch.features.auth.repository.RefreshTokenRepository;
import edu.cit.montejo.collabmatch.features.auth.security.JwtService;
import edu.cit.montejo.collabmatch.features.users.domain.User;
import edu.cit.montejo.collabmatch.features.users.repository.UserRepository;
import edu.cit.montejo.collabmatch.shared.exception.ConflictException;
import edu.cit.montejo.collabmatch.shared.exception.UnauthorizedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtService jwtService;

    private AuthService authService;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, refreshTokenRepository, jwtService, 3600);
    }

    @Test
    void registerCreatesUserAndReturnsTokens() {
        RegisterRequest request = registerRequest("ana@example.com", "Ana", "Montejo", "password123");
        when(userRepository.existsByEmailIgnoreCase("ana@example.com")).thenReturn(false);
        when(userRepository.existsByUsernameIgnoreCase("anamontejo")).thenReturn(false);
        when(jwtService.createAccessToken(any(User.class))).thenReturn("access-token");
        when(refreshTokenRepository.save(any(RefreshToken.class))).thenAnswer(invocation -> invocation.getArgument(0));

        AuthResponse response = authService.register(request);

        assertThat(response.getAccessToken()).isEqualTo("access-token");
        assertThat(response.getRefreshToken()).isNotBlank();
        assertThat(response.getUser().getEmail()).isEqualTo("ana@example.com");

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertThat(userCaptor.getValue().getUsername()).isEqualTo("anamontejo");
        assertThat(userCaptor.getValue().getRole()).isEqualTo("USER");

        ArgumentCaptor<RefreshToken> tokenCaptor = ArgumentCaptor.forClass(RefreshToken.class);
        verify(refreshTokenRepository).save(tokenCaptor.capture());
        assertThat(tokenCaptor.getValue().getExpiryDate()).isAfter(Instant.now());
    }

    @Test
    void registerRejectsDuplicateEmail() {
        RegisterRequest request = registerRequest("taken@example.com", "Taken", "User", "password123");
        when(userRepository.existsByEmailIgnoreCase("taken@example.com")).thenReturn(true);

        assertThatThrownBy(() -> authService.register(request))
                .isInstanceOf(ConflictException.class)
                .hasMessage("Email already exists");
    }

    @Test
    void loginRejectsInvalidPassword() {
        LoginRequest request = loginRequest("ana@example.com", "wrong-password");
        User user = new User(
                "ana.montejo",
                "ana@example.com",
                "Ana",
                "Montejo",
                "USER",
                new BCryptPasswordEncoder().encode("password123"),
                Instant.now()
        );
        when(userRepository.findByEmailIgnoreCase("ana@example.com")).thenReturn(Optional.of(user));

        assertThatThrownBy(() -> authService.login(request))
                .isInstanceOf(UnauthorizedException.class)
                .hasMessage("Email or password is incorrect");
    }

    private static RegisterRequest registerRequest(String email, String firstName, String lastName, String password) {
        RegisterRequest request = new RegisterRequest();
        request.setEmail(email);
        request.setFirstname(firstName);
        request.setLastname(lastName);
        request.setPassword(password);
        return request;
    }

    private static LoginRequest loginRequest(String email, String password) {
        LoginRequest request = new LoginRequest();
        request.setEmail(email);
        request.setPassword(password);
        return request;
    }
}
