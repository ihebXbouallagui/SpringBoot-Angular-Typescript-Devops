package tn.esprit.training.Controllres;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.training.DTO.SuggestionDTO;
import tn.esprit.training.DTO.SuggestionResponseDTO;
import tn.esprit.training.DTO.ProcessSuggestionDTO;
import tn.esprit.training.Entities.SuggestionStatus;
import tn.esprit.training.Services.SuggestionService;

import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/suggestions")
@RequiredArgsConstructor
public class SuggestionController {

    private final SuggestionService suggestionService;

    @PostMapping("/client")
    public ResponseEntity<SuggestionResponseDTO> createSuggestion(
            @Valid @RequestBody SuggestionDTO suggestionDTO) {
        return ResponseEntity.status(201)
                .body(suggestionService.createSuggestion(suggestionDTO));
    }

    @GetMapping("/admin")
    public ResponseEntity<List<SuggestionResponseDTO>> getAllSuggestions() {
        return ResponseEntity.ok(suggestionService.getAllSuggestions());
    }

    // ✅ Endpoint paginé
    @GetMapping("/admin/paged")
    public ResponseEntity<Page<SuggestionResponseDTO>> getAllSuggestionsPaged(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "4") int size,
            @RequestParam(defaultValue = "suggestedAt") String sortBy,
            @RequestParam(defaultValue = "desc") String direction) {

        Sort sort = direction.equalsIgnoreCase("asc")
                ? Sort.by(sortBy).ascending()
                : Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        return ResponseEntity.ok(suggestionService.getAllSuggestionsPaged(pageable));
    }

    @GetMapping("/admin/pending")
    public ResponseEntity<List<SuggestionResponseDTO>> getPendingSuggestions() {
        return ResponseEntity.ok(suggestionService.getPendingSuggestions());
    }

    @GetMapping("/admin/{id}")
    public ResponseEntity<SuggestionResponseDTO> getSuggestionById(@PathVariable Long id) {
        return ResponseEntity.ok(suggestionService.getSuggestionById(id));
    }

    @PutMapping("/admin/{id}/process")
    public ResponseEntity<SuggestionResponseDTO> processSuggestion(
            @PathVariable Long id,
            @Valid @RequestBody ProcessSuggestionDTO processDTO) {
        return ResponseEntity.ok(suggestionService.processSuggestion(id, processDTO));
    }

    @DeleteMapping("/admin/{id}")
    public ResponseEntity<Void> deleteSuggestion(@PathVariable Long id) {
        suggestionService.deleteSuggestion(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/admin/stats")
    public ResponseEntity<Map<String, Object>> getSuggestionStats() {
        return ResponseEntity.ok(suggestionService.getSuggestionStats());
    }

    @GetMapping("/admin/search/by-title")
    public ResponseEntity<List<SuggestionResponseDTO>> searchByTitle(
            @RequestParam String title) {
        return ResponseEntity.ok(suggestionService.searchByTitle(title));
    }

    @GetMapping("/admin/search")
    public ResponseEntity<List<SuggestionResponseDTO>> advancedSearchAndSort(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) SuggestionStatus status,
            @RequestParam(required = false) String clientName,
            @RequestParam(required = false) String clientEmail,
            @RequestParam(required = false, defaultValue = "date") String sortField,
            @RequestParam(required = false, defaultValue = "desc") String sortDirection) {

        List<SuggestionResponseDTO> results = suggestionService.advancedSearchAndSort(
                title, status, clientName, clientEmail, sortField, sortDirection);
        return ResponseEntity.ok(results);
    }

    @GetMapping("/admin/search/by-date")
    public ResponseEntity<List<SuggestionResponseDTO>> searchByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(suggestionService.searchByDateRange(startDate, endDate));
    }

    @GetMapping("/admin/stats/advanced")
    public ResponseEntity<Map<String, Object>> getAdvancedStats() {
        return ResponseEntity.ok(suggestionService.getAdvancedStats());
    }

    @GetMapping("/admin/sort-fields")
    public ResponseEntity<Map<String, String>> getSortFields() {
        Map<String, String> sortFields = new HashMap<>();
        sortFields.put("date", "Date de suggestion");
        sortFields.put("status", "Statut");
        sortFields.put("title", "Titre");
        sortFields.put("clientName", "Nom du client");
        sortFields.put("clientEmail", "Email du client");
        return ResponseEntity.ok(sortFields);
    }
}