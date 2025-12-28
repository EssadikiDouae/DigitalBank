package org.example.digitalbank.web;

import org.example.digitalbank.dtos.CompteDTO;
import org.example.digitalbank.dtos.DtoMapper;
import org.example.digitalbank.entities.*;
import org.example.digitalbank.repositories.ClientRepository;
import org.example.digitalbank.repositories.CompteRepository;
import org.example.digitalbank.repositories.OperationRepository;
import org.example.digitalbank.services.ClientService;
import org.example.digitalbank.services.CompteService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.example.digitalbank.enums.StatCompte;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api")
public class BankController {

    private final ClientRepository clientRepository;
    private final CompteRepository compteRepository;
    private final OperationRepository operationRepository;
    private final ClientService clientService;
    private final CompteService compteService;
    private final DtoMapper dtoMapper;

    public BankController(ClientRepository clientRepository,
                          CompteRepository compteRepository,
                          OperationRepository operationRepository,
                          ClientService clientService,
                          CompteService compteService,
                          DtoMapper dtoMapper) {
        this.clientRepository = clientRepository;
        this.compteRepository = compteRepository;
        this.operationRepository = operationRepository;
        this.clientService = clientService;
        this.compteService = compteService;
        this.dtoMapper = dtoMapper;
    }


    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalClients", clientRepository.count());
        stats.put("totalComptes", compteRepository.count());
        stats.put("totalOperations", operationRepository.count());
        stats.put("message", "Application fonctionne!");
        return stats;
    }


    @GetMapping("/clients")
    public List<Client> getAllClients() {
        return clientService.getAllClients();
    }

    @GetMapping("/clients/{id}")
    public Client getClient(@PathVariable Long id) {
        return clientService.getClientById(id);
    }


    @GetMapping("/clients/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public Client getCurrentUserClient(Authentication authentication) {
        String email = authentication.getName(); // email from JWT token

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client not found for email: " + email));

        System.out.println(" Current user client: " + client.getNom() + " (email: " + email + ")");

        return client;
    }


    @GetMapping("/clients/for-transfer")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<Client> getClientsForTransfer(Authentication authentication) {
        String currentEmail = authentication.getName();

        List<Client> allClients = clientRepository.findAll();


        List<Client> availableClients = allClients.stream()
                .filter(c -> !c.getEmail().equals(currentEmail))
                .collect(Collectors.toList());

        System.out.println("Available clients for transfer: " + availableClients.size() + " (excluding " + currentEmail + ")");

        return availableClients;
    }


    @GetMapping("/clients/by-name/{name}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public List<Client> getClientsByName(
            @PathVariable String name,
            Authentication authentication) {

        String currentEmail = authentication.getName();

        List<Client> clients = clientRepository.findAll().stream()
                .filter(c -> c.getNom().toLowerCase().contains(name.toLowerCase()))
                .filter(c -> !c.getEmail().equals(currentEmail)) // Exclude current user
                .collect(Collectors.toList());

        System.out.println("Found " + clients.size() + " clients matching '" + name + "'");

        return clients;
    }


    @GetMapping("/clients/by-email/{email}")
    public Client getClientByEmail(@PathVariable String email) {
        return clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client not found with email: " + email));
    }


    @PutMapping("/clients/me/profile")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Client> updateCurrentUserProfile(
            @RequestBody Map<String, String> updates,
            Authentication authentication) {

        String email = authentication.getName();

        System.out.println("Updating profile for: " + email);

        Client client = clientRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Client not found for email: " + email));

        if (updates.containsKey("nom")) {
            client.setNom(updates.get("nom"));
            System.out.println("Updated nom to: " + updates.get("nom"));
        }
        if (updates.containsKey("email")) {
            client.setEmail(updates.get("email"));
            System.out.println("Updated email to: " + updates.get("email"));
        }

        client = clientRepository.save(client);

        System.out.println("Profile updated successfully for: " + client.getNom());

        return ResponseEntity.ok(client);
    }

    @PostMapping("/clients")
    public Client createClient(@RequestBody Map<String, String> request) {
        String nom = request.get("nom");
        String email = request.get("email");
        return clientService.createClient(nom, email);
    }


    @PostMapping("/clients/with-user")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createClientWithUser(@RequestBody Map<String, String> request) {
        try {
            String nom = request.get("nom");
            String email = request.get("email");
            String password = request.get("password");

            System.out.println("ADMIN creating client with user: " + email);

            // Call service to create client + user
            Client client = clientService.createClientWithUser(nom, email, password);

            System.out.println("Client + User created successfully: " + client.getNom());

            return ResponseEntity.ok(client);

        } catch (Exception e) {
            System.err.println("Error creating client with user: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }

    @PutMapping("/clients/{id}")
    public Client updateClient(@PathVariable Long id, @RequestBody Map<String, String> request) {
        String nom = request.get("nom");
        String email = request.get("email");
        return clientService.updateClient(id, nom, email);
    }

    @DeleteMapping("/clients/{id}")
    public Map<String, String> deleteClient(@PathVariable Long id) {
        clientService.deleteClient(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Client et tous ses comptes/opérations supprimés avec succès!");
        response.put("clientId", String.valueOf(id));
        return response;
    }


    @GetMapping("/clients/{id}/comptes")
    public List<CompteDTO> getClientComptes(@PathVariable Long id) {
        List<CompteBancaire> comptes = clientService.getClientComptes(id);
        return comptes.stream()
                .map(dtoMapper::toCompteDTO)
                .collect(Collectors.toList());
    }


    @GetMapping("/clients/{id}/accounts")
    public List<CompteDTO> getClientAccounts(@PathVariable Long id) {
        List<CompteBancaire> comptes = clientService.getClientComptes(id);
        return comptes.stream()
                .map(dtoMapper::toCompteDTO)
                .collect(Collectors.toList());
    }


    @GetMapping("/comptes")
    public List<CompteDTO> getAllComptes() {
        List<CompteBancaire> comptes = compteService.getAllComptes();
        return comptes.stream()
                .map(dtoMapper::toCompteDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/comptes/{id}")
    public CompteDTO getCompte(@PathVariable String id) {
        CompteBancaire compte = compteService.getCompteById(id);
        return dtoMapper.toCompteDTO(compte);
    }


    @GetMapping("/comptes/client/{clientId}")
    public List<CompteDTO> getComptesByClient(@PathVariable Long clientId) {
        List<CompteBancaire> comptes = clientService.getClientComptes(clientId);
        return comptes.stream()
                .map(dtoMapper::toCompteDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/comptes/{id}/solde")
    public Map<String, Object> getSolde(@PathVariable String id) {
        double solde = compteService.consulterSolde(id);
        Map<String, Object> response = new HashMap<>();
        response.put("compteId", id);
        response.put("solde", solde);
        return response;
    }

    @PostMapping("/comptes/courant")
    public CompteDTO createCompteCourant(@RequestBody Map<String, Object> request) {
        System.out.println("========================================");
        System.out.println("CREATING COMPTE COURANT");
        System.out.println("Request received: " + request);
        System.out.println("Client ID: " + request.get("clientId"));
        System.out.println("Solde Initial: " + request.get("soldeInitial"));
        System.out.println("Decouvert: " + request.get("decouvert"));
        System.out.println("========================================");

        Long clientId = Long.valueOf(request.get("clientId").toString());
        double soldeInitial = Double.parseDouble(request.get("soldeInitial").toString());
        double decouvert = Double.parseDouble(request.get("decouvert").toString());
        String devise = request.getOrDefault("devise", "MAD").toString();

        CompteCourant compte = compteService.createCompteCourant(clientId, soldeInitial, decouvert, devise);

        System.out.println("Compte Courant created: " + compte.getId());
        System.out.println("Type: CC");

        return dtoMapper.toCompteDTO(compte);
    }

    @PostMapping("/comptes/epargne")
    public CompteDTO createCompteEpargne(@RequestBody Map<String, Object> request) {
        System.out.println("========================================");
        System.out.println("CREATING COMPTE EPARGNE");
        System.out.println("Request received: " + request);
        System.out.println("Client ID: " + request.get("clientId"));
        System.out.println("Solde Initial: " + request.get("soldeInitial"));
        System.out.println("Taux Interet: " + request.get("tauxInteret"));
        System.out.println("========================================");

        Long clientId = Long.valueOf(request.get("clientId").toString());
        double soldeInitial = Double.parseDouble(request.get("soldeInitial").toString());
        double tauxInteret = Double.parseDouble(request.get("tauxInteret").toString());
        String devise = request.getOrDefault("devise", "MAD").toString();

        CompteEpargne compte = compteService.createCompteEpargne(clientId, soldeInitial, tauxInteret, devise);

        System.out.println(" Compte Epargne created: " + compte.getId());
        System.out.println("Type: CE");

        return dtoMapper.toCompteDTO(compte);
    }

    @DeleteMapping("/comptes/{id}")
    public Map<String, String> deleteCompte(@PathVariable String id) {
        compteService.deleteCompte(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Compte et toutes ses opérations supprimés avec succès!");
        response.put("compteId", id);
        return response;
    }

    @GetMapping("/operations")
    public List<Operation> getAllOperations() {
        return operationRepository.findAll();
    }

    @GetMapping("/comptes/{id}/operations")
    public List<Operation> getOperationsByCompte(@PathVariable String id) {
        return compteService.getHistorique(id);
    }


    @GetMapping("/operations/compte/{compteId}")
    public List<Operation> getOperationsByCompteId(@PathVariable String compteId) {
        return compteService.getHistorique(compteId);
    }

    @PostMapping("/comptes/{id}/verser")
    public Operation verser(@PathVariable String id, @RequestBody Map<String, Double> request) {
        double montant = request.get("montant");
        return compteService.verser(id, montant);
    }

    @PostMapping("/comptes/{id}/retirer")
    public Operation retirer(@PathVariable String id, @RequestBody Map<String, Double> request) {
        double montant = request.get("montant");
        return compteService.retirer(id, montant);
    }

    @PostMapping("/virement")
    public Map<String, String> virement(@RequestBody Map<String, Object> request) {
        String compteSource = request.get("compteSource").toString();
        String compteDestination = request.get("compteDestination").toString();
        double montant = Double.parseDouble(request.get("montant").toString());

        compteService.virement(compteSource, compteDestination, montant);

        Map<String, String> response = new HashMap<>();
        response.put("message", "Virement effectué avec succès!");
        response.put("source", compteSource);
        response.put("destination", compteDestination);
        response.put("montant", String.valueOf(montant));
        return response;
    }

    @DeleteMapping("/operations/{id}")
    public Map<String, String> deleteOperation(@PathVariable Long id) {
        operationRepository.deleteById(id);
        Map<String, String> response = new HashMap<>();
        response.put("message", "Opération supprimée avec succès!");
        response.put("operationId", String.valueOf(id));
        return response;
    }

    @PutMapping("/comptes/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> updateCompteStatus(
            @PathVariable String id,
            @RequestBody Map<String, String> request) {

        try {
            String newStatus = request.get("statut");

            System.out.println("Changing status for compte: " + id + " to: " + newStatus);

            CompteBancaire compte = compteRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Compte not found: " + id));


            StatCompte statut;
            try {
                statut = StatCompte.valueOf(newStatus.toUpperCase());
            } catch (IllegalArgumentException e) {
                Map<String, String> error = new HashMap<>();
                error.put("message", "Invalid status: " + newStatus);
                return ResponseEntity.badRequest().body(error);
            }

            compte.setStatut(statut);
            compteRepository.save(compte);

            System.out.println("Status changed successfully");

            return ResponseEntity.ok(compte);

        } catch (Exception e) {
            System.err.println("Error changing status: " + e.getMessage());
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage());
            return ResponseEntity.badRequest().body(error);
        }
    }
}