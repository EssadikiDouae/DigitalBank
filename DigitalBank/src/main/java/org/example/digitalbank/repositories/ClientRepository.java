package org.example.digitalbank.repositories;

import org.example.digitalbank.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;  // ✅ ADD THIS IMPORT

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    List<Client> findByNomContainingIgnoreCase(String keyword);

    Optional<Client> findByEmail(String email);


}