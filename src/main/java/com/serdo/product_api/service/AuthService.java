package com.serdo.product_api.service;

import com.serdo.product_api.dto.LoginRequest;
import com.serdo.product_api.dto.LoginResponse;
import com.serdo.product_api.dto.RegisterRequest;
import com.serdo.product_api.exception.UsernameAlreadyExistsException;
import com.serdo.product_api.model.AppUser;
import com.serdo.product_api.model.Role;
import com.serdo.product_api.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import com.serdo.product_api.security.JwtService;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional
    public void register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new UsernameAlreadyExistsException(request.username());
        }

        AppUser user = new AppUser();
        user.setUsername(request.username());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setRole(Role.USER);
        userRepository.save(user);
    }

    public LoginResponse login(LoginRequest request) {
        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new BadCredentialsException("Kullanici adi veya sifre hatali"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BadCredentialsException("Kullanici adi veya sifre hatali");
        }

        return new LoginResponse(jwtService.generateToken(user));
    }
}
