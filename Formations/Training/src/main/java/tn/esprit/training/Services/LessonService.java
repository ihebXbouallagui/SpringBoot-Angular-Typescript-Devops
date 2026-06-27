package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;
import tn.esprit.training.DTO.LessonDTO;
import tn.esprit.training.Entities.Lesson;
import tn.esprit.training.Entities.TrainingModule;
import tn.esprit.training.Repositories.LessonRepository;
import tn.esprit.training.Repositories.ModuleRepository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class LessonService {

    private final LessonRepository lessonRepository;
    private final ModuleRepository moduleRepository;

    @Value("${pdf.upload.dir:uploads/pdfs}")
    private String uploadDir;

    @Value("${pdf.base.url:http://localhost:9090/uploads}")
    private String baseUrl;

    public LessonDTO create(Long moduleId, LessonDTO dto) {
        TrainingModule module = moduleRepository.findById(moduleId).orElse(null);
        if (module == null) return null;

        Lesson lesson = Lesson.builder()
                .title(dto.getTitle())
                .content(dto.getContent())
                .pdfUrl(dto.getPdfUrl())
                .orderIndex(dto.getOrderIndex())
                .module(module)
                .build();

        lesson = lessonRepository.save(lesson);
        return mapToDTO(lesson);
    }

    // UPLOAD PDF
    public LessonDTO uploadPdf(Long lessonId, MultipartFile file) {
        Lesson lesson = lessonRepository.findById(lessonId)
                .orElseThrow(() -> new RuntimeException("Lesson not found: " + lessonId));

        try {
            // Créer le dossier si nécessaire
            String absoluteUploadDir = System.getProperty("user.dir") + "/" + uploadDir;
            Path uploadPath = Paths.get(absoluteUploadDir);

            if (!Files.exists(uploadPath)) {
                Files.createDirectories(uploadPath);
                System.out.println("Dossier cree: " + uploadPath);
            }

            // Récupérer le nom original
            String originalName = file.getOriginalFilename();
            if (originalName == null) originalName = "document.pdf";

            // Garder l'extension .pdf
            if (!originalName.toLowerCase().endsWith(".pdf")) {
                originalName = originalName + ".pdf";
            }

            // Nettoyage simple : remplacer les caractères problématiques
            String safeName = originalName
                    .replace(" ", "_")
                    .replace("(", "")
                    .replace(")", "")
                    .replace("[", "")
                    .replace("]", "")
                    .replace("{", "")
                    .replace("}", "")
                    .replace(",", "")
                    .replace(";", "")
                    .replace(":", "")
                    .replace("!", "")
                    .replace("?", "")
                    .replace("&", "")
                    .replace("%", "");

            // Ajouter UUID pour éviter les doublons
            String fileName = UUID.randomUUID().toString() + "_" + safeName;
            Path filePath = uploadPath.resolve(fileName);

            // Sauvegarder le fichier
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);

            System.out.println("Fichier sauvegardé: " + filePath);

            // Supprimer l'ancien PDF si existant
            if (lesson.getPdfUrl() != null && !lesson.getPdfUrl().isEmpty()) {
                try {
                    String oldFileName = lesson.getPdfUrl()
                            .substring(lesson.getPdfUrl().lastIndexOf("/") + 1);
                    Path oldFile = uploadPath.resolve(oldFileName);
                    Files.deleteIfExists(oldFile);
                    System.out.println("Ancien PDF supprime: " + oldFileName);
                } catch (Exception e) {
                    System.err.println("Impossible de supprimer l'ancien PDF: " + e.getMessage());
                }
            }

            // URL simple et propre
            String pdfUrl = baseUrl + "/" + fileName;
            lesson.setPdfUrl(pdfUrl);
            lesson = lessonRepository.save(lesson);

            System.out.println("PDF sauvegardé: " + pdfUrl);
            return mapToDTO(lesson);

        } catch (IOException e) {
            throw new RuntimeException("Erreur upload PDF: " + e.getMessage());
        }
    }

    public List<LessonDTO> getAllByModule(Long moduleId) {
        return lessonRepository.findByModuleId(moduleId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public LessonDTO getById(Long id) {
        return lessonRepository.findById(id)
                .map(this::mapToDTO)
                .orElse(null);
    }

    public LessonDTO update(Long id, LessonDTO dto) {
        return lessonRepository.findById(id)
                .map(lesson -> {
                    lesson.setTitle(dto.getTitle());
                    lesson.setContent(dto.getContent());
                    lesson.setOrderIndex(dto.getOrderIndex());
                    lesson = lessonRepository.save(lesson);
                    return mapToDTO(lesson);
                })
                .orElse(null);
    }

    public void delete(Long id) {
        lessonRepository.findById(id).ifPresent(lesson -> {
            if (lesson.getPdfUrl() != null && !lesson.getPdfUrl().isEmpty()) {
                try {
                    String absoluteUploadDir = System.getProperty("user.dir") + "/" + uploadDir;
                    String fileName = lesson.getPdfUrl()
                            .substring(lesson.getPdfUrl().lastIndexOf("/") + 1);
                    Path filePath = Paths.get(absoluteUploadDir).resolve(fileName);
                    Files.deleteIfExists(filePath);
                    System.out.println("🗑️ PDF supprimé: " + fileName);
                } catch (IOException e) {
                    System.err.println("Erreur suppression PDF: " + e.getMessage());
                }
            }
            lessonRepository.delete(lesson);
        });
    }

    private LessonDTO mapToDTO(Lesson lesson) {
        return LessonDTO.builder()
                .id(lesson.getId())
                .title(lesson.getTitle())
                .content(lesson.getContent())
                .pdfUrl(lesson.getPdfUrl())
                .orderIndex(lesson.getOrderIndex())
                .moduleId(lesson.getModule().getId())
                .build();
    }
}