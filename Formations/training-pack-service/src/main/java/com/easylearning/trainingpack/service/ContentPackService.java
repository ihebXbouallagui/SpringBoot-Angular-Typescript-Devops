package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.ContentPackRequest;
import com.easylearning.trainingpack.dto.ContentPackResponse;

import java.util.List;

public interface ContentPackService {

    List<ContentPackResponse> findAll();
    List<ContentPackResponse> findByTrainingPackId(Long idTrainingPack);
    List<ContentPackResponse> findByFormationId(Long idFormation);
    List<ContentPackResponse> findByCertificationId(Long idCertification);
    ContentPackResponse findById(Long id);
    ContentPackResponse create(ContentPackRequest request);
    ContentPackResponse update(Long id, ContentPackRequest request);
    void deleteById(Long id);
}
