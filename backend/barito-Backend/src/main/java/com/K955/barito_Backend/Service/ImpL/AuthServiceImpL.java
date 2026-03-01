package com.K955.barito_Backend.Service.ImpL;

import com.K955.barito_Backend.DTOs.Auth.AuthResponse;
import com.K955.barito_Backend.DTOs.Auth.LoginRequest;
import com.K955.barito_Backend.DTOs.Auth.RefreshTokenRequest;
import com.K955.barito_Backend.DTOs.Auth.SignupRequest;
import com.K955.barito_Backend.Entity.RefreshToken;
import com.K955.barito_Backend.Entity.User;
import com.K955.barito_Backend.Exceptions.BadRequestException;
import com.K955.barito_Backend.Exceptions.ResourceNotFoundException;
import com.K955.barito_Backend.Repository.RefreshTokenRepository;
import com.K955.barito_Backend.Repository.UserRepository;
import com.K955.barito_Backend.Security.JwtUtil;
import com.K955.barito_Backend.Service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@Transactional
@RequiredArgsConstructor
public class AuthServiceImpL implements AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthenticationManager authenticationManager;

    @Value("${jwt.refresh-token.expiration}")
    private Long refreshTokenExpiration;

    @Override
    public AuthResponse signup(SignupRequest request) {
        Boolean check = userRepository.existsByEmail(request.email());
        if(check) throw new BadRequestException("User already exists with email: " +request.email());

        User user = User.builder()
                .name(request.name())
                .email(request.email())
                .password(request.password())
                .build();
        user.setPassword(passwordEncoder.encode(request.password()));
        userRepository.save(user);

        String accessToken = jwtUtil.generateAccessToken(user);

        String refreshToken = jwtUtil.generateRefreshToken(user);
        RefreshToken refreshToken1 = RefreshToken.builder()
                .user(user)
                .token(refreshToken)
                .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                .build();
        refreshTokenRepository.save(refreshToken1);

        return new AuthResponse(accessToken, refreshToken, user.getName(), user.getEmail());
    }

    @Override
    public AuthResponse login(LoginRequest request) {
        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.email(), request.password())
            );
        } catch (AuthenticationException e) {
            throw new BadCredentialsException("Invalid email or password");
        }

        User user = userRepository.findByEmail(request.email())
                .orElseThrow(() -> new ResourceNotFoundException("User", request.email()));

        String accessToken = jwtUtil.generateAccessToken(user);

        refreshTokenRepository.deleteByUserId(user.getId());
        refreshTokenRepository.flush();  // force delete SQL to execute

        String refreshToken = jwtUtil.generateRefreshToken(user);
        RefreshToken refreshToken1 = RefreshToken.builder()
                .user(user)
                .token(refreshToken)
                .expiryDate(Instant.now().plusMillis(refreshTokenExpiration))
                .build();
        refreshTokenRepository.save(refreshToken1);

        return new AuthResponse(accessToken, refreshToken, user.getName(), user.getEmail());
    }

    @Override
    public AuthResponse refreshToken(RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenRepository.findByToken(request.token())
                .orElseThrow(() -> new ResourceNotFoundException("RefreshToken", request.token()));

        if(refreshToken.getExpiryDate().isBefore(Instant.now())) {
            throw new BadRequestException("Refresh Token has expired, please login again");
        }

        User user = refreshToken.getUser();

        String accessToken = jwtUtil.generateAccessToken(user);

        return new AuthResponse(accessToken, refreshToken.getToken(), user.getName(), user.getEmail());
    }

    @Override
    public void logout(String token) {
        String email = jwtUtil.extractUsername(token);

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("User", email));

        RefreshToken refreshToken = refreshTokenRepository.findByUserId(user.getId())
                .orElseThrow(() -> new ResourceNotFoundException("Refresh Token", user.getId().toString()));

        refreshTokenRepository.delete(refreshToken);
    }
}
