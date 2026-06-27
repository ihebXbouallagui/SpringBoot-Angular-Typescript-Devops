package tn.esprit.training.Services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import tn.esprit.training.Entities.FormationSuggestion;

import java.util.List;

@Service
@RequiredArgsConstructor
public class EmailTemplateService {

    private final TemplateEngine templateEngine;

    /**
     * Prépare le contexte avec les données de la suggestion
     */
    private Context prepareContext(FormationSuggestion suggestion) {
        Context context = new Context();

        // Informations client
        context.setVariable("clientName", suggestion.getClientName());
        context.setVariable("clientEmail", suggestion.getClientEmail());

        // Informations suggestion
        context.setVariable("suggestionTitle", suggestion.getTitle());
        context.setVariable("suggestionDescription", suggestion.getDescription());
        context.setVariable("suggestionLevel", suggestion.getLevel());
        context.setVariable("suggestionPrice", suggestion.getPrice());
        context.setVariable("suggestionPrerequisites", suggestion.getPrerequisites());
        context.setVariable("suggestionReasons", suggestion.getReasons());
        context.setVariable("suggestedAt", suggestion.getSuggestedAt());

        // Commentaire admin (si présent)
        context.setVariable("adminComment", suggestion.getAdminComment());

        // Formation créée (si présente)
        if (suggestion.getCreatedFormation() != null) {
            context.setVariable("createdFormationTitle", suggestion.getCreatedFormation().getTitle());
            context.setVariable("createdFormationId", suggestion.getCreatedFormation().getId());
        }

        return context;
    }

    /**
     * Génère le contenu HTML pour l'email de confirmation
     */
    public String generateConfirmationEmail(FormationSuggestion suggestion) {
        Context context = prepareContext(suggestion);
        return templateEngine.process("email/confirmation", context);
    }

    /**
     * Génère le contenu HTML pour l'email d'approbation
     */
    public String generateApprovedEmail(FormationSuggestion suggestion) {
        Context context = prepareContext(suggestion);
        return templateEngine.process("email/approved", context);
    }

    /**
     * Génère le contenu HTML pour l'email de rejet
     */
    public String generateRejectedEmail(FormationSuggestion suggestion) {
        Context context = prepareContext(suggestion);
        return templateEngine.process("email/rejected", context);
    }

    /**
     * Génère le contenu HTML pour l'email "en cours"
     */
    public String generateInProgressEmail(FormationSuggestion suggestion) {
        Context context = prepareContext(suggestion);
        return templateEngine.process("email/in-progress", context);
    }

    /**
     * Génère le contenu HTML pour l'email d'implémentation
     */
    public String generateImplementedEmail(FormationSuggestion suggestion) {
        Context context = prepareContext(suggestion);
        return templateEngine.process("email/implemented", context);
    }
}