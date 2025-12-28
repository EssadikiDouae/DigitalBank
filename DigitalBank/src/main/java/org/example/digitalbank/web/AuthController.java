package org.example.digitalbank.web;

import org.example.digitalbank.entities.Client;
import org.example.digitalbank.repositories.ClientRepository;
import org.example.digitalbank.security.JwtService;
import org.example.digitalbank.dtos.LoginRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;
    private final ClientRepository clientRepository;

    public AuthController(AuthenticationManager authenticationManager,
                          JwtService jwtService,
                          ClientRepository clientRepository) {
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
        this.clientRepository = clientRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        try {

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.getUsername(),
                            request.getPassword()
                    )
            );

            UserDetails userDetails = (UserDetails) authentication.getPrincipal();


            String email = userDetails.getUsername();

            List<String> roles = userDetails.getAuthorities().stream()
                    .map(GrantedAuthority::getAuthority)
                    .filter(role -> role.startsWith("ROLE_"))
                    .collect(Collectors.toList());


            String token = jwtService.generateToken(email, roles);



            Client client = clientRepository.findByEmail(email)
                    .orElse(null);


            Map<String, Object> response = new HashMap<>();
            response.put("token", token);
            response.put("email", email);

            if (client != null) {
                response.put("username", client.getNom());
            }

            response.put("roles", roles);

            System.out.println("Login successful for: " + email);
            System.out.println("Roles: " + roles);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            System.err.println("Login failed: " + e.getMessage());
            Map<String, Object> error = new HashMap<>();
            error.put("message", "Invalid credentials");
            return ResponseEntity.status(401).body(error);
        }
    }
}