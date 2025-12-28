package org.example.digitalbank.dtos;

import org.example.digitalbank.entities.*;
import org.springframework.stereotype.Component;

@Component
public class DtoMapper {



    public ClientDTO toClientDTO(Client client) {
        if (client == null) return null;

        return ClientDTO.builder()
                .id(client.getId())
                .nom(client.getNom())
                .email(client.getEmail())
                .build();
    }


    public CompteDTO toCompteDTO(CompteBancaire compte) {
        if (compte == null) return null;

        CompteDTO dto = CompteDTO.builder()
                .id(compte.getId())
                .dateCreation(compte.getDateCreation())
                .solde(compte.getSolde())
                .statut(compte.getStatut())
                .devise(compte.getDevise())
                .build();


        if (compte.getClient() != null) {
            dto.setClientId(compte.getClient().getId());
            dto.setClientNom(compte.getClient().getNom());
        }


        if (compte instanceof CompteCourant) {
            dto.setType("CC");
            dto.setDecouvert(((CompteCourant) compte).getDecouvert());
        } else if (compte instanceof CompteEpargne) {
            dto.setType("CE");
            dto.setTauxInteret(((CompteEpargne) compte).getTauxInteret());
        }

        return dto;
    }



    public OperationDTO toOperationDTO(Operation operation) {
        if (operation == null) return null;

        OperationDTO dto = OperationDTO.builder()
                .id(operation.getId())
                .dateOp(operation.getDateOp())
                .montant(operation.getMontant())
                .type(operation.getType())
                .build();


        if (operation.getCompte() != null) {
            dto.setCompteId(operation.getCompte().getId());


            if (operation.getCompte().getClient() != null) {
                dto.setCompteClientNom(operation.getCompte().getClient().getNom());
            }
        }

        return dto;
    }
}