package tn.esprit.microservice.mis_postulation.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.microservice.mis_postulation.entities.Postulation;
import tn.esprit.microservice.mis_postulation.repositories.PostulationRepository;

import java.util.Date;
import java.util.List;

@Service
@AllArgsConstructor
public class PostulationService {

    private final PostulationRepository postulationRepository;
    private final org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    @jakarta.transaction.Transactional
    public Postulation addPostulation(Postulation postulation) {
        postulation.setDatePostulation(new Date());
        Postulation saved = postulationRepository.save(postulation);
        
        // Update job_offer count directly since they share the same DB
        try {
            int rows = jdbcTemplate.update(
                "UPDATE job_offer SET postulation_number = COALESCE(postulation_number, 0) + 1 WHERE id_joboffer = ?",
                postulation.getJobOfferId()
            );
            System.out.println("✅ Postulation count updated for JobOffer ID " + postulation.getJobOfferId() + ". Rows affected: " + rows);
        } catch (Exception e) {
            System.err.println("❌ Failed to update job offer count: " + e.getMessage());
        }
        
        return saved;
    }

    public Postulation updatePostulation(Long id, Postulation postulation) {
        Postulation existing = postulationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Postulation not found with id: " + id));
        
        existing.setNameEtudiantP(postulation.getNameEtudiantP());
        existing.setCvEtudiantP(postulation.getCvEtudiantP());
        existing.setCoverLetterP(postulation.getCoverLetterP());
        existing.setJobOfferId(postulation.getJobOfferId());
        
        return postulationRepository.save(existing);
    }

    public void deletePostulation(Long id) {
        if (!postulationRepository.existsById(id)) {
            throw new RuntimeException("Postulation not found with id: " + id);
        }
        postulationRepository.deleteById(id);
    }

    public List<Postulation> getAllPostulations() {
        return postulationRepository.findAll();
    }

    public Postulation getPostulationById(Long id) {
        return postulationRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Postulation not found with id: " + id));
    }

    public List<Postulation> getPostulationsByJobOffer(Long jobOfferId) {
        return postulationRepository.findByJobOfferId(jobOfferId);
    }
}
