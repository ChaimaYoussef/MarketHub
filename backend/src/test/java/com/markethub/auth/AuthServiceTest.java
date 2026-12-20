package com.markethub.auth;

import com.markethub.auth.dto.AuthResponse;
import com.markethub.auth.dto.LoginRequest;
import com.markethub.auth.dto.RegisterRequest;
import com.markethub.auth.service.AuthService;
import com.markethub.auth.service.CustomUserDetailsService;
import com.markethub.auth.service.JwtService;
import com.markethub.user.entity.Role;
import com.markethub.user.entity.RoleName;
import com.markethub.user.entity.User;
import com.markethub.user.repository.RoleRepository;
import com.markethub.user.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private RoleRepository roleRepository;
    @Mock
    private JwtService jwtService;
    @Mock
    private CustomUserDetailsService userDetailsService;
    @Mock
    private AuthenticationManager authenticationManager;

    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        passwordEncoder = new BCryptPasswordEncoder();
        authService = new AuthService(
                userRepository,
                roleRepository,
                passwordEncoder,
                jwtService,
                userDetailsService,
                authenticationManager
        );
    }

    @Test
    void register_defaultsToBuyerAndHashesPassword() {
        Role buyerRole = Role.builder().id(1L).name(RoleName.BUYER).build();
        when(userRepository.existsByEmailIgnoreCase("alice@example.com")).thenReturn(false);
        when(roleRepository.findByName(RoleName.BUYER)).thenReturn(Optional.of(buyerRole));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            u.setId(10L);
            return u;
        });

        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername("alice@example.com")
                .password("hashed")
                .authorities("ROLE_BUYER")
                .build();
        when(userDetailsService.loadUserByUsername("alice@example.com")).thenReturn(details);
        when(jwtService.generateToken(details)).thenReturn("jwt-token");
        when(jwtService.getExpirationMs()).thenReturn(900000L);

        RegisterRequest request = RegisterRequest.builder()
                .firstName("Alice")
                .lastName("Martin")
                .email("Alice@Example.com")
                .password("StrongPass123!")
                .build();

        AuthResponse response = authService.register(request);

        assertEquals("jwt-token", response.getAccessToken());
        assertEquals("Bearer", response.getTokenType());
        assertTrue(response.getUser().getRoles().contains("BUYER"));

        ArgumentCaptor<User> captor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(captor.capture());
        assertNotEquals("StrongPass123!", captor.getValue().getPasswordHash());
        assertTrue(passwordEncoder.matches("StrongPass123!", captor.getValue().getPasswordHash()));
    }

    @Test
    void register_rejectsDuplicateEmail() {
        when(userRepository.existsByEmailIgnoreCase("dup@example.com")).thenReturn(true);

        RegisterRequest request = RegisterRequest.builder()
                .firstName("Bob")
                .lastName("Dup")
                .email("dup@example.com")
                .password("StrongPass123!")
                .build();

        assertThrows(IllegalStateException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void register_rejectsPublicAdminRole() {
        when(userRepository.existsByEmailIgnoreCase("hacker@example.com")).thenReturn(false);

        RegisterRequest request = RegisterRequest.builder()
                .firstName("Bad")
                .lastName("Actor")
                .email("hacker@example.com")
                .password("StrongPass123!")
                .role(RoleName.ADMIN)
                .build();

        assertThrows(SecurityException.class, () -> authService.register(request));
        verify(userRepository, never()).save(any());
    }

    @Test
    void login_returnsTokenForValidCredentials() {
        Role buyerRole = Role.builder().id(1L).name(RoleName.BUYER).build();
        User user = User.builder()
                .id(1L)
                .firstName("Alice")
                .lastName("Martin")
                .email("alice@example.com")
                .passwordHash(passwordEncoder.encode("StrongPass123!"))
                .active(true)
                .roles(Set.of(buyerRole))
                .build();

        UserDetails details = org.springframework.security.core.userdetails.User
                .withUsername("alice@example.com")
                .password(user.getPasswordHash())
                .authorities("ROLE_BUYER")
                .build();

        when(userRepository.findByEmailIgnoreCase("alice@example.com")).thenReturn(Optional.of(user));
        when(userDetailsService.loadUserByUsername("alice@example.com")).thenReturn(details);
        when(jwtService.generateToken(details)).thenReturn("valid-jwt");
        when(jwtService.getExpirationMs()).thenReturn(900000L);

        AuthResponse response = authService.login(new LoginRequest("alice@example.com", "StrongPass123!"));

        assertEquals("valid-jwt", response.getAccessToken());
        assertEquals("alice@example.com", response.getUser().getEmail());
    }

    @Test
    void login_rejectsInvalidPassword() {
        when(authenticationManager.authenticate(any()))
                .thenThrow(new BadCredentialsException("Bad credentials"));

        assertThrows(
                BadCredentialsException.class,
                () -> authService.login(new LoginRequest("alice@example.com", "wrong-password"))
        );
    }
}
