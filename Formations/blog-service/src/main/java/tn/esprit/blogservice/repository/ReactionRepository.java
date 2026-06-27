package tn.esprit.blogservice.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import tn.esprit.blogservice.entity.Reaction;
import tn.esprit.blogservice.entity.enums.ReactionType;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReactionRepository extends JpaRepository<Reaction, Long> {

    List<Reaction> findByPostId(Long postId);

    List<Reaction> findByUserId(Long userId);

    Optional<Reaction> findByPostIdAndUserId(Long postId, Long userId);

    boolean existsByPostIdAndUserId(Long postId, Long userId);

    long countByPostId(Long postId);

    long countByPostIdAndType(Long postId, ReactionType type);
}
