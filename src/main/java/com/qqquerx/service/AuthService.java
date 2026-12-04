package com.qqquerx.service;

import com.qqquerx.dto.LoginRequest;
import com.qqquerx.dto.RegisterRequest;
import com.qqquerx.dto.TokenResponse;
import com.qqquerx.dto.UserResponse;
import com.qqquerx.exception.UserAlreadyExistsException;
import com.qqquerx.model.Role;
import com.qqquerx.model.User;
import com.qqquerx.repository.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class AuthService {
    private final UserRepository repository;
    private final PasswordEncoder encoder;
    private final AuthenticationManager authManager;
    private final JwtService jwtService;

    public AuthService(UserRepository repository, PasswordEncoder encoder, AuthenticationManager authManager, JwtService jwtService) {
        this.repository = repository;
        this.encoder = encoder;
        this.authManager = authManager;
        this.jwtService = jwtService;
    }

    @Transactional
    public TokenResponse register(RegisterRequest req) {
        if(repository.existsByUsername(req.username())) {
            throw new UserAlreadyExistsException(req.username());
        }
        String password = encoder.encode(req.password());
        User user = User.createUser(req.username(), password, Role.USER);
        User saved = repository.save(user);
        return new TokenResponse(jwtService.generateToken(saved));
    }

    public TokenResponse login(LoginRequest req) {
        authManager.authenticate(new UsernamePasswordAuthenticationToken(req.username(), req.password()));

        User user = repository.findByUsername(req.username()).orElseThrow();
        return new TokenResponse(jwtService.generateToken(user));
    }


}
