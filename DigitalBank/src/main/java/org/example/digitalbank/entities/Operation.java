package org.example.digitalbank.entities;

import jakarta.persistence.*;
import lombok.*;
import org.example.digitalbank.enums.TypeOp;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Operation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date dateOp;
    private double montant;

    @Enumerated(EnumType.STRING)
    private TypeOp type;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "compte_id")
    private CompteBancaire compte;
}