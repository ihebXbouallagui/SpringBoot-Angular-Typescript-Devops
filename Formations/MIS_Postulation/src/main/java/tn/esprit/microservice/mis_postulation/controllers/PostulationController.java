package tn.esprit.microservice.mis_postulation.controllers;

import lombok.AllArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.microservice.mis_postulation.entities.Postulation;
import tn.esprit.microservice.mis_postulation.services.PostulationService;

import java.util.List;

@RestController
@RequestMapping("/postulation")
@AllArgsConstructor
public class PostulationController {
    
    private final PostulationService postulationService;

    @PostMapping("/add")
    public Postulation addPostulation(@RequestBody Postulation postulation) {
        return postulationService.addPostulation(postulation);
    }

    @PutMapping("/update/{id}")
    public Postulation updatePostulation(@PathVariable Long id, @RequestBody Postulation postulation) {
        return postulationService.updatePostulation(id, postulation);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<?> deletePostulation(@PathVariable Long id) {
        try {
            postulationService.deletePostulation(id);
            return ResponseEntity.ok().build();
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/all")
    public List<Postulation> getAllPostulations() {
        return postulationService.getAllPostulations();
    }

    @GetMapping("/{id}")
    public Postulation getPostulationById(@PathVariable Long id) {
        return postulationService.getPostulationById(id);
    }

    @GetMapping("/joboffer/{jobOfferId}")
    public List<Postulation> getPostulationsByJobOffer(@PathVariable Long jobOfferId) {
        return postulationService.getPostulationsByJobOffer(jobOfferId);
    }
}
