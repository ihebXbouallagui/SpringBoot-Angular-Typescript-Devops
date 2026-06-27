package tn.esprit.avis.Controllres;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.avis.Entities.Avis;
import tn.esprit.avis.Services.AvisService;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/avis")
@RequiredArgsConstructor
public class AvisController {

    private final AvisService service;

    @PostMapping
    public ResponseEntity<Avis> create(@Valid @RequestBody Avis avis) {
        return ResponseEntity.status(201).body(service.create(avis));
    }

    @GetMapping
    public ResponseEntity<List<Avis>> getAll() {
        return ResponseEntity.ok(service.getAll());
    }

    @GetMapping("/formation/{formationId}")
    public ResponseEntity<List<Avis>> getByFormation(@PathVariable Long formationId) {
        return ResponseEntity.ok(service.getByFormation(formationId));
    }

    @GetMapping("/formation/{formationId}/average")
    public ResponseEntity<Double> getAverageRating(@PathVariable Long formationId) {
        return ResponseEntity.ok(service.getAverageRating(formationId));
    }

    @GetMapping("/formation/{formationId}/distribution")
    public ResponseEntity<Map<Integer, Long>> getDistribution(@PathVariable Long formationId) {
        return ResponseEntity.ok(service.getRatingDistribution(formationId));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/reponse")
    public ResponseEntity<Avis> reply(@PathVariable Long id, @RequestBody String reponse) {
        return ResponseEntity.ok(service.reply(id, reponse));
    }

    @PutMapping("/{id}/like")
    public ResponseEntity<Avis> like(@PathVariable Long id) {
        return ResponseEntity.ok(service.likeAvis(id));
    }

    @PutMapping("/{id}/dislike")
    public ResponseEntity<Avis> dislike(@PathVariable Long id) {
        return ResponseEntity.ok(service.dislikeAvis(id));
    }
}
