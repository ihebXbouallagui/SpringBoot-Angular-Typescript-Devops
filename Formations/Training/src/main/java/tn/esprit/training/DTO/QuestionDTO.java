package tn.esprit.training.DTO;

import lombok.Data;
import tn.esprit.training.Entities.Question;
import java.util.List;

@Data
public class QuestionDTO {
    private Long id;
    private String text;
    private Question.QuestionType type;
    private Integer points;
    private String explanation;
    private Integer orderIndex;
    private List<ChoiceDTO> choices;

    // Pour l'affichage sans les bonnes réponses (côté client)
    private List<ChoiceDTO> clientChoices;
}