package tn.esprit.training.Repositories;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import tn.esprit.training.Entities.FormationSuggestion;
import tn.esprit.training.Entities.SuggestionStatus;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface FormationSuggestionRepository extends JpaRepository<FormationSuggestion, Long> {

    // Trouver par statut
    List<FormationSuggestion> findByStatus(SuggestionStatus status);

    // Trouver par email client
    List<FormationSuggestion> findByClientEmail(String email);

    // Recherche par titre
    List<FormationSuggestion> findByTitleContainingIgnoreCase(String title);

    // Compter les suggestions en attente
    @Query("SELECT COUNT(s) FROM FormationSuggestion s WHERE s.status = 'PENDING'")
    long countPendingSuggestions();

    // Toutes les suggestions triées par priorité (PENDING en premier, puis par date)
    @Query("SELECT s FROM FormationSuggestion s ORDER BY " +
            "CASE s.status " +
            "WHEN 'PENDING' THEN 1 " +
            "WHEN 'IN_PROGRESS' THEN 2 " +
            "WHEN 'APPROVED' THEN 3 " +
            "ELSE 4 END, " +
            "s.suggestedAt DESC")
    List<FormationSuggestion> findAllOrderedByPriority();


    @Query("SELECT s FROM FormationSuggestion s WHERE " +
            "(:title IS NULL OR LOWER(s.title) LIKE LOWER(CONCAT('%', :title, '%'))) AND " +
            "(:status IS NULL OR s.status = :status) AND " +
            "(:clientName IS NULL OR LOWER(s.clientName) LIKE LOWER(CONCAT('%', :clientName, '%'))) AND " +
            "(:clientEmail IS NULL OR LOWER(s.clientEmail) LIKE LOWER(CONCAT('%', :clientEmail, '%'))) " +
            "ORDER BY " +
            "CASE WHEN :sortField = 'date' AND :sortDirection = 'asc' THEN s.suggestedAt END ASC, " +
            "CASE WHEN :sortField = 'date' AND :sortDirection = 'desc' THEN s.suggestedAt END DESC, " +
            "CASE WHEN :sortField = 'status' AND :sortDirection = 'asc' THEN s.status END ASC, " +
            "CASE WHEN :sortField = 'status' AND :sortDirection = 'desc' THEN s.status END DESC, " +
            "CASE WHEN :sortField = 'title' AND :sortDirection = 'asc' THEN s.title END ASC, " +
            "CASE WHEN :sortField = 'title' AND :sortDirection = 'desc' THEN s.title END DESC, " +
            "CASE WHEN :sortField = 'clientName' AND :sortDirection = 'asc' THEN s.clientName END ASC, " +
            "CASE WHEN :sortField = 'clientName' AND :sortDirection = 'desc' THEN s.clientName END DESC")
    List<FormationSuggestion> searchAndSort(
            @Param("title") String title,
            @Param("status") SuggestionStatus status,
            @Param("clientName") String clientName,
            @Param("clientEmail") String clientEmail,
            @Param("sortField") String sortField,
            @Param("sortDirection") String sortDirection);

    // Recherche par date
    @Query("SELECT s FROM FormationSuggestion s WHERE " +
            "CAST(s.suggestedAt AS date) BETWEEN :startDate AND :endDate " +
            "ORDER BY s.suggestedAt DESC")
    List<FormationSuggestion> findByDateRangeOrderByDateDesc(
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);


    @Query("SELECT s.status, COUNT(s) FROM FormationSuggestion s GROUP BY s.status")
    List<Object[]> countByStatus();


    @Query("SELECT FUNCTION('DATE', s.suggestedAt), COUNT(s) FROM FormationSuggestion s " +
            "GROUP BY FUNCTION('DATE', s.suggestedAt) ORDER BY FUNCTION('DATE', s.suggestedAt) DESC")
    List<Object[]> countByDay();
}