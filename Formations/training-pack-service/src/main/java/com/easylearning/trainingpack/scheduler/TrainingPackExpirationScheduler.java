package com.easylearning.trainingpack.scheduler;

import com.easylearning.trainingpack.repository.TrainingPackRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
@Slf4j
public class TrainingPackExpirationScheduler {

    private final TrainingPackRepository trainingPackRepository;

    /**
     * Vérifie et supprime les packs expirés toutes les minutes
     */
    @Scheduled(fixedRate = 60000) // Toutes les 60 secondes (1 minute)
    @Transactional
    public void deleteExpiredPacks() {
        LocalDateTime now = LocalDateTime.now();
        log.debug("Vérification des packs expirés à {}", now);
        
        var expiredPacks = trainingPackRepository.findByExpireDateBefore(now);
        
        if (!expiredPacks.isEmpty()) {
            log.info("Suppression de {} pack(s) expiré(s)", expiredPacks.size());
            expiredPacks.forEach(pack -> {
                log.info("Suppression du pack expiré: {} (ID: {}, Date d'expiration: {})", 
                    pack.getTitlePack(), pack.getIdTrainingPack(), pack.getExpireDate());
            });
            trainingPackRepository.deleteAll(expiredPacks);
            log.info("Packs expirés supprimés avec succès");
        } else {
            log.debug("Aucun pack expiré trouvé");
        }
    }
}
