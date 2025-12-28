package org.example.digitalbank;

import org.example.digitalbank.entities.*;
import org.example.digitalbank.enums.StatCompte;
import org.example.digitalbank.repositories.AppUserRepository;
import org.example.digitalbank.repositories.ClientRepository;
import org.example.digitalbank.repositories.CompteRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Date;

@SpringBootApplication
public class DigitalBankApplication {

    public static void main(String[] args) {
        SpringApplication.run(DigitalBankApplication.class, args);
    }

    @Bean
    CommandLineRunner initDatabase(AppUserRepository userRepository,
                                   ClientRepository clientRepository,
                                   CompteRepository compteRepository,
                                   PasswordEncoder passwordEncoder) {
        return args -> {
            System.out.println("=========================================");
            System.out.println("Initialisation de la base de données");
            System.out.println("=========================================");

            if (userRepository.count() > 0) {
                System.out.println("Des données existent déjà - skip initialisation");
                return;
            }

            try {

                AppUser admin = new AppUser();
                admin.setUsername("admin");
                admin.setPassword(passwordEncoder.encode("admin123"));
                admin.setEmail("admin@digitalbank.com");


                admin.addRole("ADMIN");
                admin.setActive(true);
                userRepository.save(admin);

                System.out.println("   Admin créé - Username: admin | Password: admin123");

                String[][] testUsers = {
                        {"Hassan Alami", "hassan@gmail.com", "hassan123", "hassan"},
                        {"Fatima Zahra", "fatima@gmail.com", "fatima123", "fatima"},
                        {"Mohamed Bennani", "mohamed@gmail.com", "mohamed123", "mohamed"},
                        {"Amina Tazi", "amina@gmail.com", "amina123", "amina"},
                        {"Youssef Idrissi", "youssef@gmail.com", "youssef123", "youssef"}
                };

                for (String[] userData : testUsers) {
                    String fullName = userData[0];
                    String email = userData[1];
                    String password = userData[2];
                    String username = userData[3];

                    System.out.println("Création de l'utilisateur: " + fullName);

                    try {

                        Client client = Client.builder()
                                .nom(fullName)
                                .email(email)
                                .build();
                        client = clientRepository.save(client);
                        System.out.println(" Client créé: " + client.getNom());


                        CompteCourant compteCourant = CompteCourant.builder()
                                .solde(Math.round((1000 + Math.random() * 4000) * 100.0) / 100.0)
                                .dateCreation(new Date())
                                .statut(StatCompte.ACTIVATED)
                                .devise("MAD")
                                .client(client)
                                .decouvert(500.0)
                                .build();
                        compteCourant = compteRepository.save(compteCourant);
                        System.out.println("Compte Courant créé: " + compteCourant.getSolde() + " MAD");


                        CompteEpargne compteEpargne = CompteEpargne.builder()
                                .solde(Math.round((5000 + Math.random() * 10000) * 100.0) / 100.0)
                                .dateCreation(new Date())
                                .statut(StatCompte.ACTIVATED)
                                .devise("MAD")
                                .client(client)
                                .tauxInteret(2.5)
                                .build();
                        compteEpargne = compteRepository.save(compteEpargne);
                        System.out.println("  Compte Épargne créé: " + compteEpargne.getSolde() + " MAD");


                        AppUser user = new AppUser();
                        user.setUsername(username);
                        user.setPassword(passwordEncoder.encode(password));
                        user.setEmail(email);
                        user.setFullName(fullName);
                        user.setClientId(client.getId());
                        user.addRole("USER");
                        user.setActive(true);
                        userRepository.save(user);

                        System.out.println("  User créé - Username: " + username + " | Password: " + password);
                        System.out.println("");

                    } catch (Exception e) {
                        System.err.println(" Erreur création " + fullName + ": " + e.getMessage());
                    }
                }

                System.out.println("=========================================");
                System.out.println("nitialisation terminée avec succès!");
                System.out.println("=========================================");
                System.out.println("");
                System.out.println(" COMPTES DE TEST:");
                System.out.println("------------------");
                System.out.println("ADMIN:");
                System.out.println("   Username: admin");
                System.out.println("   Password: admin123");
                System.out.println("");
                System.out.println("USERS:");
                System.out.println("   Username: hassan   | Password: hassan123");
                System.out.println("   Username: fatima   | Password: fatima123");
                System.out.println("   Username: mohamed  | Password: mohamed123");
                System.out.println("   Username: amina    | Password: amina123");
                System.out.println("   Username: youssef  | Password: youssef123");
                System.out.println("=========================================");

            } catch (Exception e) {
                System.err.println("Erreur lors de l'initialisation: " + e.getMessage());
                e.printStackTrace();
            }
        };
    }
}