package com.serdo.product_api.service;

import com.serdo.product_api.dto.LoginRequest;
import com.serdo.product_api.dto.LoginResponse;
import com.serdo.product_api.model.AppUser;
import com.serdo.product_api.model.Role;
import com.serdo.product_api.repository.UserRepository;
import com.serdo.product_api.security.JwtService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    UserRepository userRepository;

    @Mock
    JwtService jwtService;

    PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    AuthService authService;

    AppUser ali;

    @BeforeEach
    void setUp() {
        authService = new AuthService(userRepository, passwordEncoder, jwtService);
        ali = new AppUser();
        ali.setUsername("ali");
        ali.setPassword(passwordEncoder.encode("sifre1234"));
        ali.setRole(Role.USER);
    }

    @Test
    void login_dogruSifre_tokenDoner() {
        when(userRepository.findByUsername("ali")).thenReturn(Optional.of(ali));
        when(jwtService.generateToken(ali)).thenReturn("sahte-token");

        LoginResponse response = authService.login(new LoginRequest("ali", "sifre1234"));

        assertThat(response.token()).isEqualTo("sahte-token");
    }

    @Test
    void login_yanlisSifre_hataFirlatirVeTokenUretmez() {
        when(userRepository.findByUsername("ali")).thenReturn(Optional.of(ali));

        assertThatThrownBy(() -> authService.login(new LoginRequest("ali", "yanlis1234")))
                .isInstanceOf(BadCredentialsException.class);

        verify(jwtService, never()).generateToken(any());
    }

    @Test
    void login_olmayanKullanici_ayniHatayiFirlatir() {
        when(userRepository.findByUsername("yok")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> authService.login(new LoginRequest("yok", "sifre1234")))
                .isInstanceOf(BadCredentialsException.class)
                .hasMessage("Kullanici adi veya sifre hatali");
    }
}
