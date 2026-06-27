package tn.esprit.rewards.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.rewards.entity.CreditTransaction;
import java.util.List;

public interface CreditTransactionRepository extends JpaRepository<CreditTransaction, Long> {
    List<CreditTransaction> findByUserId(Long userId);  // Get all credit transactions of a user
}