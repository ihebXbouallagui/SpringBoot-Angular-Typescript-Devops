package tn.esprit.training.Services;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import tn.esprit.training.Entities.FormationSuggestion;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EmailTemplateServiceTest {

    @Mock
    private TemplateEngine templateEngine;

    @InjectMocks
    private EmailTemplateService emailTemplateService;

    @Test
    void generateConfirmationEmail_ShouldReturnHtml() {
        // Arrange
        FormationSuggestion suggestion = new FormationSuggestion();
        suggestion.setTitle("Test Title");
        
        when(templateEngine.process(eq("email/confirmation"), any(Context.class)))
                .thenReturn("<html>Received</html>");

        // Act
        String result = emailTemplateService.generateConfirmationEmail(suggestion);

        // Assert
        assertNotNull(result);
        assertEquals("<html>Received</html>", result);
    }

    @Test
    void generateApprovedEmail_ShouldReturnHtml() {
        // Arrange
        FormationSuggestion suggestion = new FormationSuggestion();
        suggestion.setTitle("Test Title");
        
        when(templateEngine.process(eq("email/approved"), any(Context.class)))
                .thenReturn("<html>Approved</html>");

        // Act
        String result = emailTemplateService.generateApprovedEmail(suggestion);

        // Assert
        assertEquals("<html>Approved</html>", result);
    }
}
