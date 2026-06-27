package tn.esprit.training.Services;

import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.esprit.training.Config.RabbitMQConsumerConfig;
import tn.esprit.training.DTO.AvisEventDTO;

@Slf4j
@Service
public class ReviewConsumer {

    @RabbitListener(queues = RabbitMQConsumerConfig.QUEUE_BAD_REVIEW)
    public void consumeBadReview(AvisEventDTO avis) {
        log.error("🚨 ALERTE PÉDAGOGIQUE CRITIQUE 🚨");
        log.error("Une formation a reçu une note de {} étoiles !", avis.getRating());
        log.error("Formation ID: {}", avis.getFormationId());
        log.error("Étudiant: {} ({})", avis.getStudentName(), avis.getStudentEmail());
        log.error("Commentaire: \"{}\"", avis.getComment());
        log.error("--------------------------------------------------");

    }
}
