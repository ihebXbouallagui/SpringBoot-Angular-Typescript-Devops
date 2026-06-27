package hackathon.gestion.hackathon.controller;

import hackathon.gestion.hackathon.model.Equipe;
import hackathon.gestion.hackathon.model.User;
import hackathon.gestion.hackathon.service.EquipeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/equipes")
@RequiredArgsConstructor
public class EquipeController {

    private final EquipeService equipeService;

    /** Créer une équipe pour un hackathon */
    @PostMapping("/hackathon/{hackathonId}")
    public ResponseEntity<Equipe> createEquipe(
            @PathVariable Long hackathonId,
            @RequestBody Equipe equipe) {
        return ResponseEntity.ok(equipeService.createEquipe(hackathonId, equipe));
    }

    /** Créer une équipe automatiquement pour un user */
    @PostMapping("/hackathon/{hackathonId}/user/{userId}")
    public ResponseEntity<Equipe> createEquipeForUser(
            @PathVariable Long hackathonId,
            @PathVariable Long userId,
            @RequestBody(required = false) String teamName) {
        String name = (teamName != null && !teamName.isEmpty()) ? teamName : "Team-" + userId;
        return ResponseEntity.ok(equipeService.createEquipeForUser(hackathonId, userId, name));
    }

    /** Rejoindre une équipe via code */
    @PostMapping("/join/{teamCode}/user/{userId}")
    public ResponseEntity<Equipe> joinEquipeByCode(
            @PathVariable String teamCode,
            @PathVariable Long userId) {
        return ResponseEntity.ok(equipeService.joinEquipeByCode(teamCode, userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Equipe> getEquipeById(@PathVariable Long id) {
        Equipe equipe = equipeService.getEquipeById(id);
        return equipe != null ? ResponseEntity.ok(equipe) : ResponseEntity.notFound().build();
    }

    /** Toutes les équipes d'un hackathon */
    @GetMapping("/hackathon/{hackathonId}")
    public List<Equipe> getEquipesByHackathon(@PathVariable Long hackathonId) {
        return equipeService.getEquipesByHackathon(hackathonId);
    }

    @GetMapping("/all")
    public List<Equipe> getAllEquipes() {
        return equipeService.getAllEquipes();
    }

    @PutMapping("/{id}")
    public ResponseEntity<Equipe> updateEquipe(@PathVariable Long id, @RequestBody Equipe equipe) {
        Equipe updated = equipeService.updateEquipe(id, equipe);
        return updated != null ? ResponseEntity.ok(updated) : ResponseEntity.notFound().build();
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteEquipe(@PathVariable Long id) {
        equipeService.deleteEquipe(id);
        return ResponseEntity.noContent().build();
    }

    /** Ajouter un membre à une équipe */
    @PostMapping("/{equipeId}/membres/{userId}")
    public ResponseEntity<User> addMembre(
            @PathVariable Long equipeId,
            @PathVariable Long userId) {
        return ResponseEntity.ok(equipeService.addMembre(equipeId, userId));
    }

    /** Retirer un membre d'une équipe */
    @DeleteMapping("/{equipeId}/membres/{userId}")
    public ResponseEntity<User> removeMembre(
            @PathVariable Long equipeId,
            @PathVariable Long userId) {
        return ResponseEntity.ok(equipeService.removeMembre(equipeId, userId));
    }
}
