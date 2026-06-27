package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.TrainingPackRequest;
import com.easylearning.trainingpack.dto.TrainingPackResponse;
import com.easylearning.trainingpack.entity.TrainingPack;
import com.easylearning.trainingpack.repository.TrainingPackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TrainingPackServiceImpl implements TrainingPackService {

    private final TrainingPackRepository trainingPackRepository;

    @Override
    @Transactional(readOnly = true)
    public List<TrainingPackResponse> findAll() {
        return trainingPackRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public TrainingPackResponse findById(Long id) {
        TrainingPack pack = trainingPackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Training Pack non trouvé avec l'id: " + id));
        return toResponse(pack);
    }

    @Override
    @Transactional
    public TrainingPackResponse create(TrainingPackRequest request) {
        TrainingPack pack = TrainingPack.builder()
                .titlePack(request.getTitlePack())
                .descriptionPack(request.getDescriptionPack())
                .expireDate(request.getExpireDate())
                .build();
        pack = trainingPackRepository.save(pack);
        
        // Log pour déboguer
        if (pack.getExpireDate() != null) {
            System.out.println("Pack créé avec date d'expiration: " + pack.getExpireDate());
        }
        
        return toResponse(pack);
    }

    @Override
    @Transactional
    public TrainingPackResponse update(Long id, TrainingPackRequest request) {
        TrainingPack pack = trainingPackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Training Pack non trouvé avec l'id: " + id));
        pack.setTitlePack(request.getTitlePack());
        pack.setDescriptionPack(request.getDescriptionPack());
        pack.setExpireDate(request.getExpireDate());
        pack = trainingPackRepository.save(pack);
        return toResponse(pack);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!trainingPackRepository.existsById(id)) {
            throw new RuntimeException("Training Pack non trouvé avec l'id: " + id);
        }
        trainingPackRepository.deleteById(id);
    }

    private TrainingPackResponse toResponse(TrainingPack entity) {
        int contentCount = entity.getContentPacks() != null ? entity.getContentPacks().size() : 0;
        String level = calculateLevel(contentCount);
        
        return TrainingPackResponse.builder()
                .idTrainingPack(entity.getIdTrainingPack())
                .titlePack(entity.getTitlePack())
                .descriptionPack(entity.getDescriptionPack())
                .createdDateP(entity.getCreatedDateP())
                .expireDate(entity.getExpireDate())
                .contentCount(contentCount)
                .level(level)
                .build();
    }
    
    private String calculateLevel(int contentCount) {
        if (contentCount >= 1 && contentCount <= 2) {
            return "Débutant";
        } else if (contentCount >= 3 && contentCount <= 5) {
            return "Intermédiaire";
        } else if (contentCount > 5) {
            return "Avancé";
        } else {
            return "Non défini";
        }
    }
}
