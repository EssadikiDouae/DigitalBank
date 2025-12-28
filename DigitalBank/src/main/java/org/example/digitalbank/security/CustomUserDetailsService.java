package org.example.digitalbank.security;

import org.example.digitalbank.entities.AppUser;
import org.example.digitalbank.repositories.AppUserRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Collection;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final AppUserRepository userRepository;

    public CustomUserDetailsService(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {

        System.out.println("Looking for user: " + username);


        AppUser user = userRepository.findByEmail(username)
                .orElseGet(() -> {

                    System.out.println("Not found by email, trying username...");
                    return userRepository.findByUsername(username)
                            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));
                });


        Collection<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority(role))
                .collect(Collectors.toList());

        System.out.println(" User found: " + user.getUsername());
        System.out.println(" User email: " + user.getEmail());
        System.out.println(" Roles: " + authorities);


        return new User(
                user.getEmail(),
                user.getPassword(),
                authorities
        );
    }
}