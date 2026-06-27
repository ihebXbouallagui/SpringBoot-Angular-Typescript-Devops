package tn.esprit.portfolio.core.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.portfolio.core.entity.PortfolioTodo;

import java.util.List;

@Repository
public interface PortfolioTodoRepository extends JpaRepository<PortfolioTodo, Long> {
    List<PortfolioTodo> findByLearnerIdOrderByCreatedAtDesc(Long learnerId);
}
