package hackathon.gestion.hackathon.service;

import org.springframework.stereotype.Service;

import hackathon.gestion.hackathon.model.Inscription;
import hackathon.gestion.hackathon.repository.InscriptionRepository;
import lombok.RequiredArgsConstructor;


@Service
@RequiredArgsConstructor
public class InscriptionService {
      
    private final InscriptionRepository inscriptionRepository ;

    public Inscription  createInscription(Inscription inscription) {
        return inscriptionRepository.save(inscription);
    }
    public void deleteInscription(Long id){
        inscriptionRepository.deleteById(id);
    }
    public Inscription getInscriptionById(Long id) {
        return inscriptionRepository.findById(id).orElse(null);
    }
    public Inscription updateInscription(Long id, Inscription updatedInscription) {
        Inscription existingInscription = inscriptionRepository.findById(id).orElse(null);
        if (existingInscription != null) {
            existingInscription.setId_user(updatedInscription.getId_user());
            return inscriptionRepository.save(existingInscription);
        }
        return null;
    }
}
