package org.example.digitalbank.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Entity
@Data @NoArgsConstructor @AllArgsConstructor @SuperBuilder
@DiscriminatorValue("CC")
public class CompteCourant extends CompteBancaire {
    private double decouvert;
}
