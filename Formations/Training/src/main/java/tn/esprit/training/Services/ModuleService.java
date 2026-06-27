package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.training.Entities.Formation;
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Repositories.FormationRepository;
import tn.esprit.training.Repositories.ModuleRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ModuleService {

    private final ModuleRepository moduleRepository;
    private final FormationRepository formationRepository;

    public TrainingModule create(Long formationId, TrainingModule module) {

        Formation formation = formationRepository.findById(formationId).orElse(null);

        if (formation == null) {
            return null;
        }

        module.setFormation(formation);
        return moduleRepository.save(module);
    }

    public List<TrainingModule> getAllByFormation(Long formationId) {
        return moduleRepository.findByFormationId(formationId);
    }

    public TrainingModule getById(Long id) {
        return moduleRepository.findById(id).orElse(null);
    }

    public TrainingModule update(Long id, TrainingModule newData) {

        TrainingModule module = getById(id);

        if (module == null) {
            return null;
        }

        module.setTitle(newData.getTitle());
        module.setContent(newData.getContent());
        module.setOrderIndex(newData.getOrderIndex());

        return moduleRepository.save(module);
    }

    public void delete(Long id) {
        moduleRepository.deleteById(id);
    }
}
