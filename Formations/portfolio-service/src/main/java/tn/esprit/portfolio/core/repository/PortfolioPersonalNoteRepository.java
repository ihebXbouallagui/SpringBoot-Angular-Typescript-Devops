package tn.esprit.portfolio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.portfolio.core.entity.PortfolioPersonalNote;

import java.util.List;

@Repository
public interface PortfolioPersonalNoteRepository extends JpaRepository<PortfolioPersonalNote, Long> {
    List<PortfolioPersonalNote> findByLearnerIdAndPortfolioCertificateIdOrderByCreatedAtDesc(Long learnerId, Long portfolioCertificateId);
}
