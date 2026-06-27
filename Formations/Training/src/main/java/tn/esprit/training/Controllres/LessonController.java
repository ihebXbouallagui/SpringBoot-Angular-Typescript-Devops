package tn.esprit.training.Controllres;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.training.DTO.LessonDTO;
import tn.esprit.training.Services.LessonService;

import java.util.List;

@RestController
@RequestMapping("/api/lessons")
@RequiredArgsConstructor
public class LessonController {

    private final LessonService service;

    @PostMapping("/module/{moduleId}")
    @ResponseStatus(org.springframework.http.HttpStatus.CREATED)
    public LessonDTO create(@PathVariable Long moduleId,
                            @RequestBody LessonDTO dto) {
        return service.create(moduleId, dto);
    }

    // ✅ Nouvel endpoint upload PDF
    @PostMapping("/{id}/upload-pdf")
    public ResponseEntity<LessonDTO> uploadPdf(
            @PathVariable Long id,
            @RequestParam("file") MultipartFile file) {
        return ResponseEntity.ok(service.uploadPdf(id, file));
    }

    @GetMapping("/module/{moduleId}")
    public List<LessonDTO> getAll(@PathVariable Long moduleId) {
        return service.getAllByModule(moduleId);
    }

    @GetMapping("/{id}")
    public LessonDTO getById(@PathVariable Long id) {
        return service.getById(id);
    }

    @PutMapping("/{id}")
    public LessonDTO update(@PathVariable Long id,
                            @RequestBody LessonDTO dto) {
        return service.update(id, dto);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(org.springframework.http.HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        service.delete(id);
    }
}