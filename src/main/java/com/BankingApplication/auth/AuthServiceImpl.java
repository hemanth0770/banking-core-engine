package com.BankingApplication.auth;

import com.BankingApplication.dto.AuthResponse;
import com.BankingApplication.dto.LoginRequest;
import com.BankingApplication.dto.RefreshTokenRequest;
import com.BankingApplication.dto.RegisterRequest;
import com.BankingApplication.databaseSequences.entity.CustomerSequence;
import com.BankingApplication.entity.User;
import com.BankingApplication.enums.UserRole;
import com.BankingApplication.enums.UserStatus;
import com.BankingApplication.exceptions.InvalidTokenException;
import com.BankingApplication.exceptions.UserAlreadyExistsException;
import com.BankingApplication.databaseSequences.repository.CustomerSequenceRepository;
import com.BankingApplication.repository.RefreshTokenRepository;
import com.BankingApplication.repository.UserRepository;
import com.BankingApplication.security.JwtProperties;
import com.BankingApplication.security.JwtService;
import com.BankingApplication.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final AuthenticationManager authenticationManager;

    private final JwtService jwtService;

    private final RefreshTokenRepository refreshTokenRepository;

    private final JwtProperties jwtProperties;

    private final CustomerSequenceRepository customerSequenceRepository;

    @Autowired
    public AuthServiceImpl(UserRepository userRepository, PasswordEncoder passwordEncoder, AuthenticationManager authenticationManager, JwtService jwtService, RefreshTokenRepository refreshTokenRepository, JwtProperties jwtProperties, CustomerSequenceRepository customerSequenceRepository) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.refreshTokenRepository = refreshTokenRepository;
        this.jwtProperties = jwtProperties;
        this.customerSequenceRepository = customerSequenceRepository;
    }

    @Override
    public void register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new UserAlreadyExistsException(
                    "Email already registered");
        }

        User user = User.builder()
                .customerId(generateCustomerId())
                .firstName(request.getFirstName())
                .lastName(request.getLastName())
                .email(request.getEmail())
                .password(
                        passwordEncoder.encode(
                                request.getPassword()))
                .role(UserRole.ROLE_CUSTOMER)
                .status(UserStatus.ACTIVE)
                .build();

        user = userRepository.save(user);
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(),
                        request.getPassword()
                )
        );

        User user = userRepository.findByEmail(request.getEmail()).orElseThrow();

        String accessToken =
                jwtService.generateAccessToken(user);

        String refreshToken =
                jwtService.generateRefreshToken(user);

        refreshTokenRepository.saveRefreshToken(
                user.getEmail(),
                refreshToken,
                jwtProperties.getRefreshTokenExpiration()
        );

        return new AuthResponse(
                accessToken,
                refreshToken
        );
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        String email = jwtService.extractUsername(request.getRefreshToken());

        User user = userRepository.findByEmail(email).orElseThrow();

        String storedToken = refreshTokenRepository.getRefreshToken(email);

        if (storedToken == null || !storedToken.equals(request.getRefreshToken())) {

            throw new InvalidTokenException(
                    "Invalid refresh token");
        }

        if (!jwtService.isTokenValid(request.getRefreshToken(), user)) {

            throw new InvalidTokenException("Refresh token expired");
        }

        String newAccessToken = jwtService.generateAccessToken(user);

        return new AuthResponse(
                newAccessToken,
                request.getRefreshToken()
        );
    }

    @Override
    public void logout(String email) {
        refreshTokenRepository.deleteRefreshToken(email);
    }

    private String generateCustomerId() {

        CustomerSequence sequence =
                customerSequenceRepository.save(
                        new CustomerSequence());

        return String.format(
                "CUST%06d",
                sequence.getId()
        );
    }
}
