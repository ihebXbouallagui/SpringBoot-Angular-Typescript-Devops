package tn.esprit.avis.Controllres;

import com.stripe.exception.StripeException;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tn.esprit.avis.Services.StripeService;

import java.util.Map;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final StripeService stripeService;

    @PostMapping("/create-checkout-session")
    public ResponseEntity<Map<String, String>> createCheckoutSession(
            @RequestParam Long formationId,
            @RequestParam String email) {
        try {
            String url = stripeService.createCheckoutSession(formationId, email);
            return ResponseEntity.ok(Map.of("url", url));
        } catch (StripeException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/confirm")
    public ResponseEntity<Void> confirmPayment(@RequestParam String sessionId) {
        try {
            stripeService.confirmPayment(sessionId);
            return ResponseEntity.ok().build();
        } catch (StripeException e) {
            return ResponseEntity.status(500).build();
        }
    }
}
