package tn.esprit.microservice.joboffer1.services;

import lombok.AllArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.microservice.joboffer1.entities.JobOffer;
import tn.esprit.microservice.joboffer1.repositories.JobOfferRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class JobOfferService {

    private final JobOfferRepository jobOfferRepository;

    // ✅ ADD
    public JobOffer addJobOffer(JobOffer jobOffer) {
        // Sauvegarder le salaire original dès la création
        if (jobOffer.getOriginalSalary() == null) {
            jobOffer.setOriginalSalary(jobOffer.getOfferSalary());
        }
        JobOffer saved = jobOfferRepository.save(jobOffer);
        checkAndUpdateSalary(saved);
        return saved;
    }

    
    public JobOffer updateJobOffer(Long id, JobOffer jobOffer) {
        JobOffer existingJobOffer = jobOfferRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("JobOffer not found with id: " + id));

        existingJobOffer.setNameJoboffer(jobOffer.getNameJoboffer());
        existingJobOffer.setDescriptionOffer(jobOffer.getDescriptionOffer());
        existingJobOffer.setContratTypeoffer(jobOffer.getContratTypeoffer());
        // Ne pas mettre à jour le salaire ici, il sera géré par checkAndUpdateSalary
        // existingJobOffer.setOfferSalary(jobOffer.getOfferSalary());
        existingJobOffer.setOfferDate(jobOffer.getOfferDate());
        existingJobOffer.setDeadlineOffer(jobOffer.getDeadlineOffer());
        existingJobOffer.setSkillsOffer(jobOffer.getSkillsOffer());
        // Only update postulation count if non-zero, to avoid overwritting with stale data
        if (jobOffer.getPostulationNumber() != null && jobOffer.getPostulationNumber() > 0) {
            existingJobOffer.setPostulationNumber(jobOffer.getPostulationNumber());
        }
        existingJobOffer.setOfferStatus(jobOffer.getOfferStatus());
        existingJobOffer.setCompany(jobOffer.getCompany());

        JobOffer updated = jobOfferRepository.save(existingJobOffer);
        checkAndUpdateSalary(updated);
        return updated;
    }

    
    public void deleteJobOffer(Long id) {
        if (!jobOfferRepository.existsById(id)) {
            throw new RuntimeException("JobOffer not found with id: " + id);
        }
        jobOfferRepository.deleteById(id);
    }

    
    
        public List<JobOffer> getAllJobOffers() {
            List<JobOffer> jobOffers = jobOfferRepository.findAll();
            jobOffers.forEach(this::checkAndUpdateSalary);
            return jobOffers;
        }


    
    private void checkAndUpdateSalary(JobOffer jobOffer) {
        if (jobOffer.getPostulationNumber() != null) {
            String currentSalary = jobOffer.getOfferSalary();
            
            try {
                double salary = Double.parseDouble(currentSalary);
                
                // Si pas de salaire original, le définir
                if (jobOffer.getOriginalSalary() == null) {
                    // Si le salaire était déjà augmenté, calculer l'original
                    if (jobOffer.getSalaryIncreased() != null && jobOffer.getSalaryIncreased()) {
                        double original = salary / 1.20;
                        jobOffer.setOriginalSalary(String.valueOf(original));
                    } else {
                        jobOffer.setOriginalSalary(currentSalary);
                    }
                }
                
                double originalSalary = Double.parseDouble(jobOffer.getOriginalSalary());
                double currentSalaryValue = Double.parseDouble(jobOffer.getOfferSalary());
                
                if (jobOffer.getPostulationNumber() < 3) {
                    // Augmenter de 20%
                    double newSalary = originalSalary * 1.20;
                    // Ne mettre à jour que si le salaire actuel est différent
                    if (Math.abs(currentSalaryValue - newSalary) > 0.01) {
                        jobOffer.setOfferSalary(String.valueOf(newSalary));
                        jobOffer.setSalaryIncreased(true);
                        jobOfferRepository.save(jobOffer);
                    }
                } else {
                    // Retourner au salaire original
                    // Ne mettre à jour que si le salaire actuel est différent de l'original
                    if (Math.abs(currentSalaryValue - originalSalary) > 0.01) {
                        jobOffer.setOfferSalary(jobOffer.getOriginalSalary());
                        jobOffer.setSalaryIncreased(false);
                        jobOfferRepository.save(jobOffer);
                    }
                }
                
            } catch (NumberFormatException e) {
                // Si le salaire n'est pas un nombre, on ne fait rien
            }
        }
    }


    
    
       
        public JobOffer getJobOfferById(Long id) {
            JobOffer jobOffer = jobOfferRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("JobOffer not found with id: " + id));
            checkAndUpdateSalary(jobOffer);
            return jobOffer;
        }

}
