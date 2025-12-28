package org.example.digitalbank.services;

import org.example.digitalbank.entities.AppUser;
import org.example.digitalbank.entities.Client;
import org.example.digitalbank.entities.CompteBancaire;
import org.example.digitalbank.entities.Operation;
import org.example.digitalbank.repositories.AppUserRepository;
import org.example.digitalbank.repositories.ClientRepository;
import org.example.digitalbank.repositories.CompteRepository;
import org.example.digitalbank.repositories.OperationRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class ClientService {

    private final ClientRepository clientRepository;
    private final CompteRepository compteRepository;
    private final OperationRepository operationRepository;
    private final AppUserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public ClientService(ClientRepository clientRepository,
                         CompteRepository compteRepository,
                         OperationRepository operationRepository,
                         AppUserRepository userRepository,
                         PasswordEncoder passwordEncoder) {
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.operationRepository = operationRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }


    public Client createClient(String nom, String email) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire!");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide!");
        }

        Client client = Client.builder()
                .nom(nom)
                .email(email)
                .build();

        return clientRepository.save(client);
    }

    public Client createClientWithUser(String nom, String email, String password) {
        if (nom == null || nom.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire!");
        }
        if (email == null || !email.contains("@")) {
            throw new IllegalArgumentException("Email invalide!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new IllegalArgumentException("Le mot de passe est obligatoire!");
        }


        if (userRepository.findByUsername(email).isPresent()) {
            throw new RuntimeException("Un utilisateur existe déjà avec cet email!");
        }


        Client client = Client.builder()
                .nom(nom)
                .email(email)
                .build();
        client = clientRepository.save(client);

        AppUser user = new AppUser();
        user.setUsername(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setEmail(email);
        user.setFullName(nom);
        user.addRole("USER");
        user.setClientId(client.getId());
        user.setActive(true);

        userRepository.save(user);

        System.out.println("Client créé: " + nom);
        System.out.println("User créé: " + email);

        return client;
    }


    public Client updateClient(Long id, String nom, String email) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client introuvable avec id: " + id));

        if (nom != null && !nom.trim().isEmpty()) {
            client.setNom(nom);
        }
        if (email != null && email.contains("@")) {
            client.setEmail(email);


            userRepository.findAll().stream()
                    .filter(u -> u.getClientId() != null && u.getClientId().equals(id))
                    .findFirst()
                    .ifPresent(user -> {
                        user.setEmail(email);
                        user.setFullName(nom);
                        userRepository.save(user);
                    });
        }

        return clientRepository.save(client);
    }


    public void deleteClient(Long id) {
        Client client = clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client introuvable avec id: " + id));


        List<CompteBancaire> comptes = compteRepository.findAll().stream()
                .filter(c -> c.getClient() != null && c.getClient().getId().equals(id))
                .toList();


        for (CompteBancaire compte : comptes) {
            List<Operation> operations = compte.getOperations();
            if (operations != null && !operations.isEmpty()) {
                operationRepository.deleteAll(operations);
            }
            compteRepository.delete(compte);
        }


        userRepository.findAll().stream()
                .filter(u -> u.getClientId() != null && u.getClientId().equals(id))
                .findFirst()
                .ifPresent(userRepository::delete);


        clientRepository.delete(client);
    }


    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    public Client getClientById(Long id) {
        return clientRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Client introuvable avec id: " + id));
    }


    public List<CompteBancaire> getClientComptes(Long clientId) {
        Client client = getClientById(clientId);

        return compteRepository.findAll().stream()
                .filter(c -> c.getClient() != null && c.getClient().getId().equals(clientId))
                .toList();
    }
}