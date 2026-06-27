package tn.esprit.training.Services;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import tn.esprit.training.Entities.FormationSuggestion;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService templateService;  // NOUVEAU : Injection du service de template

    // 1. Email de confirmation après soumission
    public void sendSuggestionConfirmation(FormationSuggestion suggestion) {
        try {
            String htmlContent = templateService.generateConfirmationEmail(suggestion);
            sendHtmlEmail(suggestion.getClientEmail(), "✅ Suggestion reçue - EZ-Learning", htmlContent);
            log.info("Email de confirmation envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Erreur envoi email confirmation: {}", e.getMessage());
            // Fallback: envoyer en texte simple en cas d'erreur
            sendTextFallback(suggestion, "confirmation");
        }
    }

    // 2. Email pour suggestion APPROUVÉE
    public void sendApprovedNotification(FormationSuggestion suggestion) {
        try {
            String htmlContent = templateService.generateApprovedEmail(suggestion);
            sendHtmlEmail(suggestion.getClientEmail(), "🎉 Félicitations ! Votre suggestion a été APPROUVÉE !", htmlContent);
            log.info("Email d'approbation envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Erreur envoi email approbation: {}", e.getMessage());
            sendTextFallback(suggestion, "approved");
        }
    }

    // 3. Email pour suggestion REJETÉE
    public void sendRejectedNotification(FormationSuggestion suggestion) {
        try {
            String htmlContent = templateService.generateRejectedEmail(suggestion);
            sendHtmlEmail(suggestion.getClientEmail(), "📝 Information concernant votre suggestion", htmlContent);
            log.info("Email de rejet envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Erreur envoi email rejet: {}", e.getMessage());
            sendTextFallback(suggestion, "rejected");
        }
    }

    // 4. Email pour suggestion EN COURS
    public void sendInProgressNotification(FormationSuggestion suggestion) {
        try {
            String htmlContent = templateService.generateInProgressEmail(suggestion);
            sendHtmlEmail(suggestion.getClientEmail(), "⏳ Votre suggestion est en cours d'étude", htmlContent);
            log.info("Email 'en cours' envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Erreur envoi email en cours: {}", e.getMessage());
            sendTextFallback(suggestion, "inprogress");
        }
    }

    // 5. Email pour suggestion IMPLÉMENTÉE
    public void sendImplementedNotification(FormationSuggestion suggestion) {
        try {
            String htmlContent = templateService.generateImplementedEmail(suggestion);
            sendHtmlEmail(suggestion.getClientEmail(), "🚀 Votre suggestion a été IMPLÉMENTÉE !", htmlContent);
            log.info("Email d'implémentation envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Erreur envoi email implémentation: {}", e.getMessage());
            sendTextFallback(suggestion, "implemented");
        }
    }

    /**
     * Méthode utilitaire pour envoyer un email HTML
     */
    private void sendHtmlEmail(String to, String subject, String htmlContent) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject(subject);
        helper.setText(htmlContent, true); // true = contenu HTML

        mailSender.send(message);
    }

    /**
     * Fallback: envoi en texte simple en cas d'erreur HTML
     */
    private void sendTextFallback(FormationSuggestion suggestion, String type) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(suggestion.getClientEmail());

            switch (type) {
                case "confirmation":
                    message.setSubject("✅ Suggestion reçue - EZ-Learning");
                    message.setText(buildConfirmationText(suggestion));
                    break;
                case "approved":
                    message.setSubject("🎉 Votre suggestion a été APPROUVÉE !");
                    message.setText(buildApprovedText(suggestion));
                    break;
                case "rejected":
                    message.setSubject("📝 Information concernant votre suggestion");
                    message.setText(buildRejectedText(suggestion));
                    break;
                case "inprogress":
                    message.setSubject("⏳ Votre suggestion est en cours d'étude");
                    message.setText(buildInProgressText(suggestion));
                    break;
                case "implemented":
                    message.setSubject("🚀 Votre suggestion a été IMPLÉMENTÉE !");
                    message.setText(buildImplementedText(suggestion));
                    break;
            }

            mailSender.send(message);
            log.info("Email texte (fallback) envoyé à {}", suggestion.getClientEmail());
        } catch (Exception e) {
            log.error("Fallback aussi en échec: {}", e.getMessage());
        }
    }

    // ============ VOS MÉTHODES DE TEXTE EXISTANTES (à conserver pour le fallback) ============

    private String buildConfirmationText(FormationSuggestion suggestion) {
        return String.format(
                "Bonjour %s,\n\n" +
                        "✅ Nous avons bien reçu votre suggestion pour la formation :\n" +
                        "📚 \"%s\"\n\n" +
                        "Votre suggestion est maintenant en cours d'examen par notre équipe pédagogique.\n" +
                        "Vous recevrez un email dès qu'une décision sera prise.\n\n" +
                        "Récapitulatif de votre suggestion :\n" +
                        "- Titre : %s\n" +
                        "- Description : %s\n" +
                        "- Niveau : %s\n" +
                        "- Prix suggéré : %.2f DT\n\n" +
                        "Merci de contribuer à l'amélioration d'EZ-Learning !\n\n" +
                        "Cordialement,\n" +
                        "L'équipe EZ-Learning",
                suggestion.getClientName(),
                suggestion.getTitle(),
                suggestion.getTitle(),
                suggestion.getDescription() != null ? suggestion.getDescription() : "Non spécifié",
                suggestion.getLevel() != null ? suggestion.getLevel() : "Non spécifié",
                suggestion.getPrice() != null ? suggestion.getPrice() : 0
        );
    }

    private String buildApprovedText(FormationSuggestion suggestion) {
        return String.format(
                "Bonjour %s,\n\n" +
                        "🎉 **BONNE NOUVELLE** 🎉\n\n" +
                        "Votre suggestion pour la formation \"%s\" a été **APPROUVÉE** !\n\n" +
                        "Commentaire de notre équipe :\n" +
                        "\"%s\"\n\n" +
                        "Nous allons maintenant travailler sur la création de cette formation.\n" +
                        "Vous serez informé(e) dès son lancement sur la plateforme.\n\n" +
                        "Merci pour votre précieuse contribution à l'amélioration de notre catalogue !\n\n" +
                        "Cordialement,\n" +
                        "L'équipe EZ-Learning",
                suggestion.getClientName(),
                suggestion.getTitle(),
                suggestion.getAdminComment() != null ? suggestion.getAdminComment() : "Excellente idée !"
        );
    }

    private String buildRejectedText(FormationSuggestion suggestion) {
        return String.format(
                "Bonjour %s,\n\n" +
                        "Nous avons étudié avec attention votre suggestion pour la formation \"%s\".\n\n" +
                        "Commentaire de notre équipe :\n" +
                        "\"%s\"\n\n" +
                        "Malheureusement, nous ne pouvons pas donner suite à cette suggestion pour le moment.\n" +
                        "Cependant, nous vous encourageons vivement à nous soumettre d'autres idées !\n\n" +
                        "Chaque suggestion est précieuse et nous aide à améliorer notre plateforme.\n\n" +
                        "Cordialement,\n" +
                        "L'équipe EZ-Learning",
                suggestion.getClientName(),
                suggestion.getTitle(),
                suggestion.getAdminComment() != null ? suggestion.getAdminComment() : "Nous ne pouvons pas accepter cette suggestion pour l'instant."
        );
    }

    private String buildInProgressText(FormationSuggestion suggestion) {
        return String.format(
                "Bonjour %s,\n\n" +
                        "⏳ **MISE À JOUR** ⏳\n\n" +
                        "Votre suggestion pour la formation \"%s\" est actuellement **EN COURS D'ÉTUDE** par notre équipe pédagogique.\n\n" +
                        "Commentaire de notre équipe :\n" +
                        "\"%s\"\n\n" +
                        "Nous prenons le temps d'analyser votre suggestion en détail.\n" +
                        "Vous recevrez une réponse définitive dans les prochains jours.\n\n" +
                        "Merci pour votre patience !\n\n" +
                        "Cordialement,\n" +
                        "L'équipe EZ-Learning",
                suggestion.getClientName(),
                suggestion.getTitle(),
                suggestion.getAdminComment() != null ? suggestion.getAdminComment() : "Nous étudions votre suggestion avec attention."
        );
    }

    private String buildImplementedText(FormationSuggestion suggestion) {
        String formationInfo = "";
        if (suggestion.getCreatedFormation() != null) {
            formationInfo = String.format(
                    "\n\n🔗 La formation \"%s\" est maintenant disponible sur notre plateforme !\n" +
                            "Rendez-vous dans le catalogue pour vous y inscrire.",
                    suggestion.getCreatedFormation().getTitle()
            );
        }

        return String.format(
                "Bonjour %s,\n\n" +
                        "🚀 **GÉNIAL** 🚀\n\n" +
                        "Votre suggestion pour la formation \"%s\" a été **IMPLÉMENTÉE** !%s\n\n" +
                        "Commentaire de notre équipe :\n" +
                        "\"%s\"\n\n" +
                        "Merci d'avoir contribué à l'enrichissement de notre catalogue !\n" +
                        "Votre idée fait maintenant partie d'EZ-Learning.\n\n" +
                        "Nous espérons que cette formation rencontrera un grand succès !\n\n" +
                        "Cordialement,\n" +
                        "L'équipe EZ-Learning",
                suggestion.getClientName(),
                suggestion.getTitle(),
                formationInfo,
                suggestion.getAdminComment() != null ? suggestion.getAdminComment() : "Votre suggestion a été implémentée avec succès !"
        );
    }
}