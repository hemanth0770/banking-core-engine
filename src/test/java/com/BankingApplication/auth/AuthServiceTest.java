package com.BankingApplication.auth;

import com.BankingApplication.databaseSequences.entity.CustomerSequence;
import com.BankingApplication.databaseSequences.repository.CustomerSequenceRepository;
import com.BankingApplication.dto.AuthResponse;
import com.BankingApplication.dto.LoginRequest;
import com.BankingApplication.dto.RefreshTokenRequest;
import com.BankingApplication.dto.RegisterRequest;
import com.BankingApplication.entity.User;
import com.BankingApplication.enums.UserRole;
import com.BankingApplication.enums.UserStatus;
import com.BankingApplication.exceptions.InvalidTokenException;
import com.BankingApplication.exceptions.UserAlreadyExistsException;
import com.BankingApplication.repository.RefreshTokenRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.security.JwtProperties;
import com.BankingApplication.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class AuthServiceTest {
    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private AuthenticationManager authenticationManager;

    @Mock
    private JwtService jwtService;

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private JwtProperties jwtProperties;

    @Mock
    private CustomerSequenceRepository customerSequenceRepository;

    @InjectMocks
    private AuthServiceImpl authService;

    private RegisterRequest registerRequest;

    @BeforeEach
    void setUp() {

        registerRequest =
                new RegisterRequest(
                        "Hemanth",
                        "K",
                        "hemanth@gmail.com",
                        "Password@123"
                );
    }

    @Test
    void shouldRegisterUserSuccessfully() {
        CustomerSequence sequence =
                new CustomerSequence();

        sequence.setId(1L);

        when(userRepository.existsByEmail(
                registerRequest.getEmail()))
                .thenReturn(false);

        when(passwordEncoder.encode(
                registerRequest.getPassword()))
                .thenReturn("encoded-password");

        when(customerSequenceRepository.save(any()))
                .thenReturn(sequence);

        authService.register(registerRequest);

        verify(userRepository)
                .save(any(User.class));
    }

    @Test
    void shouldThrowExceptionWhenEmailAlreadyExists() {
        when(userRepository.existsByEmail(
                registerRequest.getEmail()))
                .thenReturn(true);

        assertThrows(
                UserAlreadyExistsException.class,
                () -> authService.register(
                        registerRequest)
        );
    }

    @Test
    void shouldLoginSuccessful() {
        User user =
                User.builder()
                        .email("hemanth@gmail.com")
                        .password("encoded")
                        .role(UserRole.ROLE_CUSTOMER)
                        .status(UserStatus.ACTIVE)
                        .build();

        LoginRequest request =
                new LoginRequest(
                        "hemanth@gmail.com",
                        "Password@123"
                );

        when(userRepository.findByEmail(
                request.getEmail()))
                .thenReturn(Optional.of(user));

        when(jwtService.generateAccessToken(user))
                .thenReturn("access-token");

        when(jwtService.generateRefreshToken(user))
                .thenReturn("refresh-token");

        when(jwtProperties
                .getRefreshTokenExpiration())
                .thenReturn(604800000L);

        AuthResponse response =
                authService.login(request);

        assertEquals(
                "access-token",
                response.getAccessToken());

        assertEquals(
                "refresh-token",
                response.getRefreshToken());

        verify(refreshTokenRepository)
                .saveRefreshToken(
                        eq(user.getEmail()),
                        eq("refresh-token"),
                        anyLong()
                );
    }

    @Test
    void shouldProvideAccessTokenAfterRefreshTokenSuccess(){
        RefreshTokenRequest request =
                new RefreshTokenRequest(
                        "refresh-token"
                );

        User user =
                User.builder()
                        .email("hemanth@gmail.com")
                        .build();

        when(jwtService.extractUsername(
                "refresh-token"))
                .thenReturn(
                        "hemanth@gmail.com");

        when(userRepository.findByEmail(
                "hemanth@gmail.com"))
                .thenReturn(Optional.of(user));

        when(refreshTokenRepository
                .getRefreshToken(
                        "hemanth@gmail.com"))
                .thenReturn("refresh-token");

        when(jwtService.isTokenValid(
                "refresh-token",
                user))
                .thenReturn(true);

        when(jwtService.generateAccessToken(
                user))
                .thenReturn("new-access-token");

        AuthResponse response =
                authService.refreshToken(
                        request);


        assertEquals(
                "new-access-token",
                response.getAccessToken());
    }

    @Test
    void shouldThrowExceptionWhenRefreshTokenDoesNotMatchRedis() {

        String requestToken = "refresh-token-from-client";

        String redisToken = "different-token-in-redis";

        RefreshTokenRequest request =
                new RefreshTokenRequest(
                        requestToken
                );

        User user = User.builder()
                .email("test@gmail.com")
                .build();

        when(jwtService.extractUsername(
                requestToken))
                .thenReturn(user.getEmail());

        when(userRepository.findByEmail(
                user.getEmail()))
                .thenReturn(Optional.of(user));

        when(refreshTokenRepository
                .getRefreshToken(
                        user.getEmail()))
                .thenReturn(redisToken);

        assertThrows(
                InvalidTokenException.class,
                () -> authService.refreshToken(
                        request
                )
        );
    }

    @Test
    void shouldDeleteRefreshTokenOnLogout() {

        authService.logout(
                "hemanth@gmail.com");

        verify(refreshTokenRepository)
                .deleteRefreshToken(
                        "hemanth@gmail.com");
    }
}
