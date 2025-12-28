package org.example.digitalbank.services;

import org.example.digitalbank.dtos.AuthResponse;
import org.example.digitalbank.dtos.LoginRequest;
import org.example.digitalbank.dtos.RegisterRequest;
import org.example.digitalbank.entities.AppUser;
import org.example.digitalbank.entities.Client;
import org.example.digitalbank.entities.CompteCourant;
import org.example.digitalbank.enums.StatCompte;
import org.example.digitalbank.repositories.AppUserRepository;
import org.example.digitalbank.repositories.ClientRepository;
import org.example.digitalbank.repositories.CompteRepository;
import org.example.digitalbank.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;
import java.util.UUID;

@Service
@Transactional
public class AuthService {

    private final AppUserRepository userRepository;
    private final ClientRepository clientRepository;
    private final CompteRepository compteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;
    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    public AuthService(AppUserRepository userRepository,
                       ClientRepository clientRepository,
                       CompteRepository compteRepository,
                       PasswordEncoder passwordEncoder,
                       JwtService jwtService,
                       AuthenticationManager authenticationManager,
                       UserDetailsService userDetailsService) {
        this.userRepository = userRepository;
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtService = jwtService;
        this.authenticationManager = authenticationManager;
        this.userDetailsService = userDetailsService;
    }

    public AuthResponse login(LoginRequest request) {
        System.out.println("Login attempt for: " + request.getUsername());

        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getUsername(),
                        request.getPassword()
                )
        );

        System.out.println("Authentication successful for: " + authentication.getName());

        AppUser user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("User not found: " + request.getUsername()));

        System.out.println("User found: " + user.getUsername());
        System.out.println("User email: " + user.getEmail());


        List<String> roles = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .toList();


        String token = jwtService.generateToken(user.getEmail(), roles);

        System.out.println("Login successful");
        System.out.println("Token generated with email: " + user.getEmail());
        System.out.println("Roles: " + roles);

        return new AuthResponse(token, user.getUsername(), user.getEmail(), roles);
    }
}