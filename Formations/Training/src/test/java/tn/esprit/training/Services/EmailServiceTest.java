package tn.esprit.training.Services;

import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import tn.esprit.training.Entities.FormationSuggestion;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;
    @Mock
    private EmailTemplateService templateService;

    @InjectMocks
    private EmailService emailService;

    private FormationSuggestion suggestion;

    @BeforeEach
    void setUp() {
        suggestion = FormationSuggestion.builder()
                .clientName("User")
                .clientEmail("user@example.com")
                .title("New Java Course")
                .build();
    }

    @Test
    void sendSuggestionConfirmation_ShouldInvokeMailSender() {
        // Arrange
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateService.generateConfirmationEmail(any())).thenReturn("<html>Content</html>");

        // Act
        emailService.sendSuggestionConfirmation(suggestion);

        // Assert
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendApprovedNotification_ShouldInvokeMailSender() {
        // Arrange
        MimeMessage mimeMessage = mock(MimeMessage.class);
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);
        when(templateService.generateApprovedEmail(any())).thenReturn("<html>Approved</html>");

        // Act
        emailService.sendApprovedNotification(suggestion);

        // Assert
        verify(mailSender).send(any(MimeMessage.class));
    }

    @Test
    void sendSuggestionConfirmation_WhenHtmlFails_ShouldUseTextFallback() {
        // Arrange
        when(templateService.generateConfirmationEmail(any())).thenThrow(new RuntimeException("Template error"));

        // Act
        emailService.sendSuggestionConfirmation(suggestion);

        // Assert
        verify(mailSender).send(any(SimpleMailMessage.class));
    }
}
