package hackathon.gestion.hackathon.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import hackathon.gestion.hackathon.model.Hackathon;
import hackathon.gestion.hackathon.model.Inscription;
import hackathon.gestion.hackathon.service.HackathonService;
import hackathon.gestion.hackathon.service.InscriptionService;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
public class InscriptionController {

       private final InscriptionService inscriptionService;
       private final HackathonService hackathonService;  
   
    @GetMapping("/createInscription")
    public Inscription createInscription() {
       Hackathon hackathon = hackathonService.getHackathonById(2L); 
       Inscription inscription = new Inscription();
         inscription.setId_user(1L); 
         inscription.setHackathon(hackathon);
            inscriptionService.createInscription(inscription);
         return inscription ;
    }
    @GetMapping("/deleteInscription/{id}")
    public void deleteInscription(@PathVariable Long id) {
        inscriptionService.deleteInscription(id);  
    }
      @GetMapping("/getInscription/{id}") 
      public Inscription getInscriptionById(@PathVariable Long id) {
         return inscriptionService.getInscriptionById(id);
      }
      @GetMapping("/updateInscription/{id}")
      public Inscription updateInscription(@PathVariable Long id) {
         Inscription inscription = inscriptionService.getInscriptionById(id);
         if (inscription != null) {
             inscription.setId_user(2L); // Mise à jour de l'ID utilisateur
             Inscription updatedInscription = inscriptionService.updateInscription(id, inscription);        
               return updatedInscription;
         } else {

               return null; // Ou gérer le cas où l'inscription n'existe pas
            }
         }


    
}
