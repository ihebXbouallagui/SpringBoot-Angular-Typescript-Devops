package tn.esprit.avis.Services;

import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockedStatic;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import tn.esprit.avis.Clients.TrainingClient;
import tn.esprit.avis.Entities.Enrollment;
import tn.esprit.avis.Repositories.EnrollmentRepository;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class StripeServiceTest {

    @Mock
    private EnrollmentRepository enrollmentRepository;

    @Mock
    private TrainingClient trainingClient;

    @InjectMocks
    private StripeService stripeService;

    private MockedStatic<Session> mockedSession;

    @BeforeEach
    void setUp() {
        mockedSession = mockStatic(Session.class);
        ReflectionTestUtils.setField(stripeService, "stripeKey", "sk_test_dummy");
        stripeService.init();
    }

    @AfterEach
    void tearDown() {
        mockedSession.close();
    }

    @Test
    void createCheckoutSession_ShouldReturnUrl_WhenSuccessful() throws StripeException {
        // Arrange
        Long formationId = 1L;
        String email = "student@esprit.tn";
        
        Map<String, Object> mockFormation = new HashMap<>();
        mockFormation.put("title", "Test Course");
        mockFormation.put("price", 50.0);
        
        when(trainingClient.getFormationById(formationId)).thenReturn(mockFormation);

        Session mockSess = mock(Session.class);
        when(mockSess.getId()).thenReturn("sess_123");
        when(mockSess.getUrl()).thenReturn("https://stripe.com/mock-url");
        
        mockedSession.when(() -> Session.create(any(SessionCreateParams.class))).thenReturn(mockSess);

        // Act
        String url = stripeService.createCheckoutSession(formationId, email);

        // Assert
        assertEquals("https://stripe.com/mock-url", url);
        verify(enrollmentRepository, times(1)).save(any(Enrollment.class));
    }

    @Test
    void confirmPayment_ShouldUpdateStatus_WhenPaid() throws StripeException {
        // Arrange
        String sessionId = "sess_123";
        Session mockSess = mock(Session.class);
        when(mockSess.getPaymentStatus()).thenReturn("paid");
        
        mockedSession.when(() -> Session.retrieve(sessionId)).thenReturn(mockSess);

        Enrollment enrollment = Enrollment.builder()
                .stripeSessionId(sessionId)
                .status("PENDING")
                .build();
        
        when(enrollmentRepository.findAll()).thenReturn(Collections.singletonList(enrollment));

        // Act
        stripeService.confirmPayment(sessionId);

        // Assert
        assertEquals("COMPLETED", enrollment.getStatus());
        verify(enrollmentRepository, times(1)).save(enrollment);
    }
}
