package org.example.digitalbank.entities;

import jakarta.persistence.*;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Entity
@Data
public class AppUser {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password;

    private String email;
    private String fullName;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> roles = new ArrayList<>();

    private boolean active = true;
    private Long clientId;


    public void addRole(String role) {
        String normalizedRole = role.replace("ROLE_", "");


        String roleWithPrefix = "ROLE_" + normalizedRole;

        if (!this.roles.contains(roleWithPrefix)) {
            this.roles.add(roleWithPrefix);
            System.out.println("Added role: " + roleWithPrefix);
        }
    }
}