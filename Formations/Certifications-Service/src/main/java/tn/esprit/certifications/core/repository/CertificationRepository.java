package tn.esprit.certifications.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.certifications.core.entity.Certification;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface CertificationRepository extends JpaRepository<Certification, Long> {

    List<Certification> findByOwnerEmail(String ownerEmail);

    long countByExpiryDateBefore(LocalDate date);

    long countByExpiryDateAfter(LocalDate date);

    long countByExpiryDateBetween(LocalDate start, LocalDate end);

    List<Certification> findByExpiryDateBetween(LocalDate start, LocalDate end);

    List<Certification> findByNameContainingIgnoreCaseOrDescriptionContainingIgnoreCaseOrVersionContainingIgnoreCase(
            String name, String description, String version
    );

    List<Certification> findByOwnerEmailAndExpiryDateAfter(String ownerEmail, LocalDate date);

    List<Certification> findByOwnerEmailAndExpiryDateBefore(String ownerEmail, LocalDate date);

    Optional<Certification> findByPublicToken(String publicToken);

    java.util.List<Certification> findByNameIgnoreCase(String name);

    java.util.List<Certification> findByNameIgnoreCaseAndIdNot(String name, Long id);
}

