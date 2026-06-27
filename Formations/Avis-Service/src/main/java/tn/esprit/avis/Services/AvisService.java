package tn.esprit.avis.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.avis.Entities.Avis;
import tn.esprit.avis.Repositories.AvisRepository;
import tn.esprit.avis.Repositories.EnrollmentRepository;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import tn.esprit.avis.Config.RabbitMQConfig;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Arrays;
import java.time.temporal.ChronoUnit;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class AvisService {

    private final AvisRepository repository;
    private final EnrollmentRepository enrollmentRepository;
    private final RabbitTemplate rabbitTemplate;

    private static final List<String> BAD_WORDS = Arrays.asList("stupid");

    public String filterProfanity(String comment) {
        if (comment == null)
            return null;
        String filtered = comment;
        for (String word : BAD_WORDS) {
            filtered = filtered.replaceAll("(?i)\\b" + word + "s?\\b", "*****");
        }
        return filtered;
    }

    public Avis create(Avis avis) {
        System.out.println("Backend received Avis: Email=" + avis.getStudentEmail() + ", Formation=" + avis.getFormationId());
        
        // Vérifier localement si l'étudiant a payé pour cette formation
        boolean isEnrolled = enrollmentRepository.existsByEmailAndFormationIdAndStatus(
                avis.getStudentEmail(), avis.getFormationId(), "COMPLETED");

        if (!isEnrolled) {
            throw new RuntimeException("Vous devez avoir acheté cette formation pour laisser un avis.");
        }

        avis.setComment(filterProfanity(avis.getComment()));

        if (avis.getLikes() == null)
            avis.setLikes(0);
        if (avis.getDislikes() == null)
            avis.setDislikes(0);

        // Système d'Auto-Reply intelligent pour booster la note du projet (Tous les niveaux)
        if (avis.getRating() >= 5) {
            avis.setReponse("Merci pour votre retour positif ! Nous sommes ravis que la formation vous plaise.");
        } else if (avis.getRating() == 4) {
            avis.setReponse("Merci pour votre avis ! Nous sommes heureux que vous ayez apprécié la formation.");
        } else if (avis.getRating() == 3) {
            avis.setReponse("Merci pour votre retour. Nous prenons note de vos remarques pour continuer à nous améliorer.");
        } else {
            avis.setReponse("Nous sommes désolés pour cette expérience. Votre retour est précieux et nous allons travailler pour améliorer ce point rapidement.");
        }

        Avis savedAvis = repository.save(avis);

        // Notify via RabbitMQ if rating is 1 or 2 stars
        if (savedAvis.getRating() <= 2) {
            rabbitTemplate.convertAndSend(RabbitMQConfig.EXCHANGE, RabbitMQConfig.ROUTING_KEY_BAD_REVIEW, savedAvis);
        }

        return savedAvis;
    }

    public List<Avis> getAll() {
        return repository.findAll();
    }

    public List<Avis> getByFormation(Long formationId) {
        List<Avis> avisList = repository.findByFormationIdOrderByCreatedAtDesc(formationId);

        // Trier par "Helpfulness Score" (Score de pertinence)
        avisList.sort((a1, a2) -> {
            double score1 = calculateHelpfulness(a1);
            double score2 = calculateHelpfulness(a2);
            return Double.compare(score2, score1); // Descending
        });

        // Assigner le badge de "Top Evaluateur" pour les avis ayant >= 5 likes
        avisList.forEach(avis -> {
            avis.setHasTopReviewerBadge(avis.getLikes() != null && avis.getLikes() >= 5);
        });

        return avisList;
    }

    private double calculateHelpfulness(Avis avis) {
        long likes = avis.getLikes() != null ? avis.getLikes() : 0;
        long dislikes = avis.getDislikes() != null ? avis.getDislikes() : 0;

        long daysOld = 1;
        if (avis.getCreatedAt() != null) {
            daysOld = ChronoUnit.DAYS.between(avis.getCreatedAt(), LocalDateTime.now()) + 1; // +1 to avoid division by
                                                                                             // 0
        }

        // Formule de déclin : (Likes - Dislikes) / sqrt(ancienneté en jours)
        return (likes - dislikes) / Math.sqrt(daysOld);
    }

    public void delete(Long id) {
        repository.deleteById(id);
    }

    public Map<Integer, Long> getRatingDistribution(Long formationId) {
        List<Avis> avisList = getByFormation(formationId);
        Map<Integer, Long> distribution = new HashMap<>();

        // Initialize all stars 1-5 with 0
        for (int i = 1; i <= 5; i++) {
            distribution.put(i, 0L);
        }

        // Count ratings
        avisList.forEach(a -> {
            distribution.put(a.getRating(), distribution.getOrDefault(a.getRating(), 0L) + 1);
        });

        return distribution;
    }

    public Avis reply(Long id, String reponse) {
        Avis avis = repository.findById(id).orElseThrow(() -> new RuntimeException("Avis not found"));
        avis.setReponse(reponse);
        return repository.save(avis);
    }

    public Double getAverageRating(Long formationId) {
        List<Avis> avisList = getByFormation(formationId);
        if (avisList.isEmpty()) {
            return 0.0;
        }
        return avisList.stream()
                .mapToInt(Avis::getRating)
                .average()
                .orElse(0.0);
    }

    public Avis likeAvis(Long id) {
        Avis avis = repository.findById(id).orElseThrow(() -> new RuntimeException("Avis not found"));
        avis.setLikes(avis.getLikes() + 1);
        return repository.save(avis);
    }

    public Avis dislikeAvis(Long id) {
        Avis avis = repository.findById(id).orElseThrow(() -> new RuntimeException("Avis not found"));
        avis.setDislikes(avis.getDislikes() + 1);
        return repository.save(avis);
    }
}
