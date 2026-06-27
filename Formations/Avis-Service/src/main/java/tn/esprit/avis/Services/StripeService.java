package tn.esprit.avis.Services;

import com.stripe.Stripe;
import com.stripe.exception.StripeException;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.avis.Clients.TrainingClient;
import tn.esprit.avis.Entities.Enrollment;
import tn.esprit.avis.Repositories.EnrollmentRepository;

import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class StripeService {

    private final EnrollmentRepository enrollmentRepository;
    private final TrainingClient trainingClient;

    @Value("${stripe.api.key}")
    private String stripeKey;

    @PostConstruct
    public void init() {
        // Chargement de la clé depuis les propriétés
        Stripe.apiKey = stripeKey;
    }

    public String createCheckoutSession(Long formationId, String email) throws StripeException {
        String normalizedEmail = email == null ? "" : email.trim().toLowerCase();

        // Récupérer les détails de la formation depuis le service Training
        Map<String, Object> formation = trainingClient.getFormationById(formationId);
        String title = (String) formation.get("title");
        Double price = formation.get("price") != null ? Double.valueOf(formation.get("price").toString()) : 0.0;

        SessionCreateParams params = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl("http://localhost:4200/courses?success=true&formationId=" + formationId + "&session_id={CHECKOUT_SESSION_ID}")
                .setCancelUrl("http://localhost:4200/courses?canceled=true")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("eur")
                                .setUnitAmount((long) (price * 100))
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName(title)
                                        .build())
                                .build())
                        .build())
                .putMetadata("email", normalizedEmail)
                .putMetadata("formationId", String.valueOf(formationId))
                .build();

        Session session = Session.create(params);

        // Créer une inscription en attente
        Enrollment enrollment = Enrollment.builder()
                .email(normalizedEmail)
                .formationId(formationId)
                .stripeSessionId(session.getId())
                .status("PENDING")
                .build();
        enrollmentRepository.save(enrollment);

        return session.getUrl();
    }

    public void confirmPayment(String sessionId) throws StripeException {
        Session session = Session.retrieve(sessionId);
        if ("paid".equals(session.getPaymentStatus())) {
            enrollmentRepository.findByStripeSessionId(sessionId).ifPresent(enrollment -> {
                enrollment.setStatus("COMPLETED");
                enrollmentRepository.save(enrollment);
            });
        }
    }
}
