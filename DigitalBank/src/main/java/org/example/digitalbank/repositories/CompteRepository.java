package org.example.digitalbank.repositories;

import org.example.digitalbank.entities.CompteBancaire;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CompteRepository extends JpaRepository<CompteBancaire, String> {
}
