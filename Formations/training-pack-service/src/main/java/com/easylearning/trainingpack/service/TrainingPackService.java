package com.easylearning.trainingpack.service;

import com.easylearning.trainingpack.dto.TrainingPackRequest;
import com.easylearning.trainingpack.dto.TrainingPackResponse;

import java.util.List;

public interface TrainingPackService {

    List<TrainingPackResponse> findAll();
    TrainingPackResponse findById(Long id);
    TrainingPackResponse create(TrainingPackRequest request);
    TrainingPackResponse update(Long id, TrainingPackRequest request);
    void deleteById(Long id);
}
