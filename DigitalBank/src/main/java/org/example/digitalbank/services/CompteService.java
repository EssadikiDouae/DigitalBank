package org.example.digitalbank.services;

import org.example.digitalbank.entities.*;
import org.example.digitalbank.enums.StatCompte;
import org.example.digitalbank.enums.TypeOp;
import org.example.digitalbank.repositories.ClientRepository;
import org.example.digitalbank.repositories.CompteRepository;
import org.example.digitalbank.repositories.OperationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

@Service
@Transactional
public class CompteService {

    private final CompteRepository compteRepository;
    private final OperationRepository operationRepository;
    private final ClientRepository clientRepository;

    public CompteService(CompteRepository compteRepository,
                         OperationRepository operationRepository,
                         ClientRepository clientRepository) {
        this.compteRepository = compteRepository;
        this.operationRepository = operationRepository;
        this.clientRepository = clientRepository;
    }

    public CompteCourant createCompteCourant(Long clientId, double soldeInitial, double decouvert, String devise) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client introuvable avec id: " + clientId));

        if (soldeInitial < 0) {
            throw new IllegalArgumentException("Le solde initial ne peut pas être négatif!");
        }

        CompteCourant compte = CompteCourant.builder()
                .dateCreation(new Date())
                .solde(soldeInitial)
                .statut(StatCompte.ACTIVATED)
                .devise(devise != null ? devise : "MAD")
                .client(client)
                .decouvert(decouvert)
                .build();

        return compteRepository.save(compte);
    }

    public CompteEpargne createCompteEpargne(Long clientId, double soldeInitial, double tauxInteret, String devise) {
        Client client = clientRepository.findById(clientId)
                .orElseThrow(() -> new RuntimeException("Client introuvable avec id: " + clientId));

        if (soldeInitial < 0) {
            throw new IllegalArgumentException("Le solde initial ne peut pas être négatif!");
        }

        CompteEpargne compte = CompteEpargne.builder()
                .dateCreation(new Date())
                .solde(soldeInitial)
                .statut(StatCompte.ACTIVATED)
                .devise(devise != null ? devise : "MAD")
                .client(client)
                .tauxInteret(tauxInteret)
                .build();

        return compteRepository.save(compte);
    }


    public Operation verser(String compteId, double montant) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif!");
        }

        CompteBancaire compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec id: " + compteId));

        if (compte.getStatut() == StatCompte.SUSPENDED) {
            throw new RuntimeException("Opération refusée: Ce compte est SUSPENDU. Veuillez contacter l'administrateur.");
        }

        if (compte.getStatut() == StatCompte.CREATED) {
            throw new RuntimeException("Opération refusée: Ce compte est en cours de création. Il doit être ACTIVÉ d'abord.");
        }

        if (compte.getStatut() != StatCompte.ACTIVATED) {
            throw new RuntimeException("Le compte n'est pas activé!");
        }


        compte.setSolde(compte.getSolde() + montant);
        compteRepository.save(compte);

        Operation operation = Operation.builder()
                .dateOp(new Date())
                .montant(montant)
                .type(TypeOp.CREDIT)
                .compte(compte)
                .build();

        return operationRepository.save(operation);
    }

    public Operation retirer(String compteId, double montant) {
        if (montant <= 0) {
            throw new IllegalArgumentException("Le montant doit être positif!");
        }

        CompteBancaire compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec id: " + compteId));


        if (compte.getStatut() == StatCompte.SUSPENDED) {
            throw new RuntimeException("Opération refusée: Ce compte est SUSPENDU. Veuillez contacter l'administrateur.");
        }

        if (compte.getStatut() == StatCompte.CREATED) {
            throw new RuntimeException("Opération refusée: Ce compte est en cours de création. Il doit être ACTIVÉ d'abord.");
        }


        if (compte.getStatut() != StatCompte.ACTIVATED) {
            throw new RuntimeException("Le compte n'est pas activé!");
        }


        double soldeDisponible = compte.getSolde();


        if (compte instanceof CompteCourant) {
            soldeDisponible += ((CompteCourant) compte).getDecouvert();
        }

        if (montant > soldeDisponible) {
            throw new RuntimeException("Solde insuffisant! Solde disponible: " + soldeDisponible);
        }


        compte.setSolde(compte.getSolde() - montant);
        compteRepository.save(compte);


        Operation operation = Operation.builder()
                .dateOp(new Date())
                .montant(montant)
                .type(TypeOp.DEBIT)
                .compte(compte)
                .build();

        return operationRepository.save(operation);
    }

    public void virement(String compteSourceId, String compteDestId, double montant) {
        if (compteSourceId.equals(compteDestId)) {
            throw new IllegalArgumentException("Les comptes source et destination doivent être différents!");
        }


        CompteBancaire compteSource = compteRepository.findById(compteSourceId)
                .orElseThrow(() -> new RuntimeException("Compte source introuvable"));

        CompteBancaire compteDest = compteRepository.findById(compteDestId)
                .orElseThrow(() -> new RuntimeException("Compte destination introuvable"));


        if (compteSource.getStatut() == StatCompte.SUSPENDED) {
            throw new RuntimeException("Virement refusé: Le compte source est SUSPENDU.");
        }

        if (compteSource.getStatut() == StatCompte.CREATED) {
            throw new RuntimeException("Virement refusé: Le compte source n'est pas encore activé.");
        }


        if (compteDest.getStatut() == StatCompte.SUSPENDED) {
            throw new RuntimeException("Virement refusé: Le compte destination est SUSPENDU.");
        }

        if (compteDest.getStatut() == StatCompte.CREATED) {
            throw new RuntimeException("Virement refusé: Le compte destination n'est pas encore activé.");
        }

        retirer(compteSourceId, montant);
        verser(compteDestId, montant);
    }

    public double consulterSolde(String compteId) {
        CompteBancaire compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec id: " + compteId));
        return compte.getSolde();
    }


    public List<Operation> getHistorique(String compteId) {
        CompteBancaire compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec id: " + compteId));

        return operationRepository.findAll().stream()
                .filter(op -> op.getCompte().getId().equals(compteId))
                .toList();
    }

    public List<CompteBancaire> getAllComptes() {
        return compteRepository.findAll();
    }

    public CompteBancaire getCompteById(String id) {
        return compteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec id: " + id));
    }


    public void deleteCompte(String compteId) {
        CompteBancaire compte = compteRepository.findById(compteId)
                .orElseThrow(() -> new RuntimeException("Compte introuvable avec id: " + compteId));

        List<Operation> operations = operationRepository.findAll().stream()
                .filter(op -> op.getCompte().getId().equals(compteId))
                .toList();

        operationRepository.deleteAll(operations);


        compteRepository.delete(compte);
    }
}