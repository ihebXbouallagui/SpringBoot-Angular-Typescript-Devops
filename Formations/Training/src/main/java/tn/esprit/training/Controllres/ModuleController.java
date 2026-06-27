package tn.esprit.training.Controllres;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Services.ModuleService;

import java.util.List;

@RestController
@RequestMapping("/api/modules")
@RequiredArgsConstructor
public class ModuleController {

    private final ModuleService service;

    @PostMapping("/formation/{formationId}")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public TrainingModule create(@PathVariable Long formationId,
                                 @RequestBody TrainingModule module) {
        return service.create(formationId, module);
    }

    @GetMapping("/formation/{formationId}")
    public List<TrainingModule> getAllByFormation(@PathVariable Long formationId) {
        return service.getAllByFormation(formationId);
    }

    @GetMapping("/{id}")
    public TrainingModule getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public TrainingModule update(@PathVariable Long id,
                                 @RequestBody TrainingModule module) {
        return service.update(id, module);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}
