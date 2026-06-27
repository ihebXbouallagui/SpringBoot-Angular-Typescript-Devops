package hackathon.gestion.hackathon.repository;

import hackathon.gestion.hackathon.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByEmail(String email);

    @Query("SELECT u FROM User u WHERE u.equipe.id_equipe = :equipeId")
    List<User> findByEquipeId(@Param("equipeId") Long equipeId);
}
