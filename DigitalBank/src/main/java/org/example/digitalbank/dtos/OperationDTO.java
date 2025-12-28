package org.example.digitalbank.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.example.digitalbank.enums.TypeOp;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperationDTO {
    private Long id;
    private Date dateOp;
    private double montant;
    private TypeOp type;

    private String compteId;

    private String compteClientNom;
}