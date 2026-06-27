package hackathon.gestion.hackathon.service;

import hackathon.gestion.hackathon.model.Equipe;
import hackathon.gestion.hackathon.model.Hackathon;
import hackathon.gestion.hackathon.model.User;
import hackathon.gestion.hackathon.repository.EquipeRepository;
import hackathon.gestion.hackathon.repository.HackathonRepository;
import hackathon.gestion.hackathon.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Random;

@Service
@RequiredArgsConstructor
public class EquipeService {

    private final EquipeRepository equipeRepository;
    private final HackathonRepository hackathonRepository;
    private final UserRepository userRepository;
    private final Random random = new Random();

    /**
     * Génère un code unique à 4 chiffres.
     */
    private String generateUniqueTeamCode() {
        String code;
        int attempts = 0;
        do {
            code = String.format("%04d", random.nextInt(10000));
            attempts++;
            if (attempts > 100) {
                throw new RuntimeException("Impossible de générer un code unique après 100 tentatives");
            }
        } while (equipeRepository.findByTeamCode(code).isPresent());
        return code;
    }

    /**
     * Crée une équipe pour un hackathon donné avec un code unique.
     * Le leader_id doit correspondre à un User existant.
     */
    public Equipe createEquipe(Long hackathonId, Equipe equipe) {
        Hackathon hackathon = hackathonRepository.findById(hackathonId)
                .orElseThrow(() -> new RuntimeException("Hackathon introuvable : " + hackathonId));
        equipe.setHackathon(hackathon);
        
        // Générer un code unique si non fourni
        if (equipe.getTeamCode() == null || equipe.getTeamCode().isEmpty()) {
            equipe.setTeamCode(generateUniqueTeamCode());
        }
        
        return equipeRepository.save(equipe);
    }

    /**
     * Crée une équipe automatiquement pour un user (leader) avec un code unique.
     * Crée l'utilisateur s'il n'existe pas.
     */
    public Equipe createEquipeForUser(Long hackathonId, Long userId, String teamName) {
        Hackathon hackathon = hackathonRepository.findById(hackathonId)
                .orElseThrow(() -> new RuntimeException("Hackathon introuvable : " + hackathonId));
        
        // Récupérer ou créer l'utilisateur
        User user = userRepository.findById(userId).orElseGet(() -> {
            User newUser = new User();
            newUser.setUsername("User-" + userId);
            newUser.setEmail("user" + userId + "@example.com");
            return userRepository.save(newUser);
        });

        // Vérifier que le user n'appartient pas déjà à une équipe
        if (user.getEquipe() != null) {
            throw new RuntimeException("Le user " + userId + " appartient déjà à l'équipe " + user.getEquipe().getId_equipe());
        }

        Equipe equipe = new Equipe();
        equipe.setNom(teamName);
        equipe.setHackathon(hackathon);
        equipe.setLeader_id(user.getId_user());
        equipe.setTeamCode(generateUniqueTeamCode());
        
        Equipe savedEquipe = equipeRepository.save(equipe);
        
        // Ajouter le leader à l'équipe
        user.setEquipe(savedEquipe);
        userRepository.save(user);
        
        return savedEquipe;
    }

    /**
     * Rejoindre une équipe via son code.
     * Crée l'utilisateur s'il n'existe pas.
     */
    public Equipe joinEquipeByCode(String teamCode, Long userId) {
        Equipe equipe = equipeRepository.findByTeamCode(teamCode)
                .orElseThrow(() -> new RuntimeException("Aucune équipe trouvée avec le code : " + teamCode));
        
        // Récupérer ou créer l'utilisateur
        User user = userRepository.findById(userId).orElseGet(() -> {
            User newUser = new User();
            newUser.setUsername("User-" + userId);
            newUser.setEmail("user" + userId + "@example.com");
            return userRepository.save(newUser);
        });

        // Vérifier que le user n'appartient pas déjà à une équipe
        if (user.getEquipe() != null) {
            // Si l'utilisateur est déjà dans cette équipe, retourner l'équipe
            if (user.getEquipe().getId_equipe().equals(equipe.getId_equipe())) {
                return equipe;
            }
            throw new RuntimeException("Vous appartenez déjà à l'équipe '" + user.getEquipe().getNom() + "'. Vous devez d'abord quitter cette équipe.");
        }

        user.setEquipe(equipe);
        userRepository.save(user);
        
        return equipe;
    }

    public Equipe getEquipeById(Long id) {
        return equipeRepository.findById(id).orElse(null);
    }

    public List<Equipe> getEquipesByHackathon(Long hackathonId) {
        return equipeRepository.findByHackathonId(hackathonId);
    }

    public List<Equipe> getAllEquipes() {
        return equipeRepository.findAll();
    }

    public Equipe updateEquipe(Long id, Equipe updatedEquipe) {
        Equipe existing = equipeRepository.findById(id).orElse(null);
        if (existing != null) {
            existing.setNom(updatedEquipe.getNom());
            existing.setLeader_id(updatedEquipe.getLeader_id());
            return equipeRepository.save(existing);
        }
        return null;
    }

    public void deleteEquipe(Long id) {
        equipeRepository.deleteById(id);
    }

    /**
     * Ajoute un membre à une équipe.
     * Vérifie que le user n'appartient pas déjà à une autre équipe.
     */
    public User addMembre(Long equipeId, Long userId) {
        Equipe equipe = equipeRepository.findById(equipeId)
                .orElseThrow(() -> new RuntimeException("Équipe introuvable : " + equipeId));
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User introuvable : " + userId));

        if (user.getEquipe() != null) {
            throw new RuntimeException("Le user " + userId + " appartient déjà à l'équipe " + user.getEquipe().getId_equipe());
        }

        user.setEquipe(equipe);
        return userRepository.save(user);
    }

    /**
     * Retire un membre d'une équipe.
     */
    public User removeMembre(Long equipeId, Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new RuntimeException("User introuvable : " + userId));

        if (user.getEquipe() == null || !user.getEquipe().getId_equipe().equals(equipeId)) {
            throw new RuntimeException("Le user " + userId + " n'appartient pas à l'équipe " + equipeId);
        }

        user.setEquipe(null);
        return userRepository.save(user);
    }
}
