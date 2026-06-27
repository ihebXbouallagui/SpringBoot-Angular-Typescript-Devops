package tn.esprit.payment.service;

import com.stripe.Stripe;
import com.stripe.model.checkout.Session;
import com.stripe.param.checkout.SessionCreateParams;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tn.esprit.payment.dto.PaymentRequestDto;
import tn.esprit.payment.entity.PaymentStatus;
import tn.esprit.payment.entity.PaymentTransaction;
import tn.esprit.payment.repository.PaymentRepository;

import java.util.Optional;

@Service
public class StripeService {

    @Value("${stripe.api.key}")
    private String stripeApiKey;

    @Value("${app.frontend.url}")
    private String frontendUrl;

    private final PaymentRepository paymentRepository;
    private final org.springframework.web.client.RestTemplate restTemplate;

    public StripeService(PaymentRepository paymentRepository, org.springframework.web.client.RestTemplate restTemplate) {
        this.paymentRepository = paymentRepository;
        this.restTemplate = restTemplate;
    }

    @PostConstruct
    public void init() {
        Stripe.apiKey = stripeApiKey;
    }

    public String createCheckoutSession(PaymentRequestDto request) throws Exception {
        SessionCreateParams params = SessionCreateParams.builder()
                .addPaymentMethodType(SessionCreateParams.PaymentMethodType.CARD)
                .setMode(SessionCreateParams.Mode.PAYMENT)
                .setSuccessUrl(frontendUrl + "/portfolio/certificates/" + request.getCertificationId() + "?payment=success")
                .setCancelUrl(frontendUrl + "/portfolio/certificates/" + request.getCertificationId() + "?payment=cancel")
                .addLineItem(SessionCreateParams.LineItem.builder()
                        .setQuantity(1L)
                        .setPriceData(SessionCreateParams.LineItem.PriceData.builder()
                                .setCurrency("usd")
                                .setUnitAmount((long) (request.getPrice() * 100))
                                .setProductData(SessionCreateParams.LineItem.PriceData.ProductData.builder()
                                        .setName(request.getCertificationName())
                                        .build())
                                .build())
                        .build())
                .putMetadata("learnerId", request.getLearnerId().toString())
                .putMetadata("certificationId", request.getCertificationId().toString())
                .build();

        Session session = Session.create(params);

        PaymentTransaction transaction = PaymentTransaction.builder()
                .learnerId(request.getLearnerId())
                .certificationId(request.getCertificationId())
                .amount(request.getPrice())
                .currency("usd")
                .stripeSessionId(session.getId())
                .status(PaymentStatus.PENDING)
                .build();

        paymentRepository.save(transaction);

        return session.getUrl();
    }

    public void fulfillPayment(String sessionId) {
        Optional<PaymentTransaction> transactionOpt = paymentRepository.findByStripeSessionId(sessionId);
        if (transactionOpt.isPresent()) {
            PaymentTransaction transaction = transactionOpt.get();
            transaction.setStatus(PaymentStatus.COMPLETED);
            transaction.setCompletedAt(java.time.LocalDateTime.now());
            paymentRepository.save(transaction);
            
            // Notify portfolio-service
            try {
                String portfolioUrl = "http://localhost:8086/api/internal/portfolio/entries/" + transaction.getCertificationId() + "/mark-paid";
                restTemplate.put(portfolioUrl, null);
            } catch (Exception e) {
                // Log error but don't fail fulfillment
                System.err.println("Failed to notify portfolio-service: " + e.getMessage());
            }
        }
    }
}
