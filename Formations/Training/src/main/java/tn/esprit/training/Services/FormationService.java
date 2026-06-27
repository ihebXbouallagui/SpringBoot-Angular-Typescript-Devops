package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import tn.esprit.training.Entities.Formation;
import tn.esprit.training.Repositories.FormationRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FormationService {

    private final FormationRepository repository;

    public Formation create(Formation formation) {
        return repository.save(formation);
    }

    public List<Formation> getAll() {
        return repository.findAll();
    }

    // ✅ Nouvelle méthode paginée
    public Page<Formation> getAllPaged(Pageable pageable) {
        return repository.findAll(pageable);
    }

    public List<Formation> getActiveFormations() {
        return repository.findByActiveTrue();
    }

    public Formation getById(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Formation not found with id: " + id));
    }

    public Formation update(Long id, Formation newData) {
        Formation formation = getById(id);
        formation.setTitle(newData.getTitle());
        formation.setDescription(newData.getDescription());
        formation.setLevel(newData.getLevel());
        formation.setPrice(newData.getPrice());
        formation.setActive(newData.getActive());
        return repository.save(formation);
    }

    public void delete(Long id) {
        Formation formation = repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Formation not found with id: " + id));
        repository.delete(formation);
    }
}