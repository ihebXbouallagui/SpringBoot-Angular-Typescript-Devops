package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.ContentPackRequest;
import com.easylearning.trainingpack.dto.ContentPackResponse;
import com.easylearning.trainingpack.entity.ContentPack;
import com.easylearning.trainingpack.entity.TrainingPack;
import com.easylearning.trainingpack.repository.ContentPackRepository;
import com.easylearning.trainingpack.repository.TrainingPackRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class ContentPackServiceImpl implements ContentPackService {

    private final ContentPackRepository contentPackRepository;
    private final TrainingPackRepository trainingPackRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ContentPackResponse> findAll() {
        return contentPackRepository.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentPackResponse> findByTrainingPackId(Long idTrainingPack) {
        return contentPackRepository.findByTrainingPack_IdTrainingPack(idTrainingPack).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentPackResponse> findByFormationId(Long idFormation) {
        return contentPackRepository.findByIdFormation(idFormation).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<ContentPackResponse> findByCertificationId(Long idCertification) {
        return contentPackRepository.findByIdCertification(idCertification).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public ContentPackResponse findById(Long id) {
        ContentPack content = contentPackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Content Pack non trouvé avec l'id: " + id));
        return toResponse(content);
    }

    @Override
    @Transactional
    public ContentPackResponse create(ContentPackRequest request) {
        TrainingPack trainingPack = trainingPackRepository.findById(request.getIdTrainingPack())
                .orElseThrow(() -> new RuntimeException("Training Pack non trouvé avec l'id: " + request.getIdTrainingPack()));
        ContentPack content = ContentPack.builder()
                .trainingPack(trainingPack)
                .idFormation(request.getIdFormation())
                .idCertification(request.getIdCertification())
                .descriptionContent(request.getDescriptionContent())
                .build();
        content = contentPackRepository.save(content);
        return toResponse(content);
    }

    @Override
    @Transactional
    public ContentPackResponse update(Long id, ContentPackRequest request) {
        ContentPack content = contentPackRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Content Pack non trouvé avec l'id: " + id));
        if (!content.getTrainingPack().getIdTrainingPack().equals(request.getIdTrainingPack())) {
            TrainingPack trainingPack = trainingPackRepository.findById(request.getIdTrainingPack())
                    .orElseThrow(() -> new RuntimeException("Training Pack non trouvé avec l'id: " + request.getIdTrainingPack()));
            content.setTrainingPack(trainingPack);
        }
        content.setIdFormation(request.getIdFormation());
        content.setIdCertification(request.getIdCertification());
        content.setDescriptionContent(request.getDescriptionContent());
        content = contentPackRepository.save(content);
        return toResponse(content);
    }

    @Override
    @Transactional
    public void deleteById(Long id) {
        if (!contentPackRepository.existsById(id)) {
            throw new RuntimeException("Content Pack non trouvé avec l'id: " + id);
        }
        contentPackRepository.deleteById(id);
    }

    private ContentPackResponse toResponse(ContentPack entity) {
        return ContentPackResponse.builder()
                .idContentPack(entity.getIdContentPack())
                .idTrainingPack(entity.getTrainingPack().getIdTrainingPack())
                .idFormation(entity.getIdFormation())
                .idCertification(entity.getIdCertification())
                .descriptionContent(entity.getDescriptionContent())
                .build();
    }
}
