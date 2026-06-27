package com.example.validation.repository;
import com.example.validation.model.Score;
import org.springframework.data.jpa.repository.JpaRepository;



public interface ScoreRepository extends JpaRepository<Score, Long> {
	java.util.List<Score> findByUserId(Long userId);
	java.util.List<Score> findByDefiId(Long defiId);
    
}
