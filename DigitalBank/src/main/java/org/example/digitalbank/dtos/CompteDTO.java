package org.example.digitalbank.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.digitalbank.enums.StatCompte;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompteDTO {
    private String id;
    private Date dateCreation;
    private double solde;
    private StatCompte statut;
    private String devise;
    private String type;


    private Long clientId;
    private String clientNom;


    private Double decouvert;
    private Double tauxInteret;
}