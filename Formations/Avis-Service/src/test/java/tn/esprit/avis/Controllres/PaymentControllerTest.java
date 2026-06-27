package tn.esprit.avis.Controllres;

import com.stripe.exception.StripeException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import tn.esprit.avis.Services.StripeService;

import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@ExtendWith(MockitoExtension.class)
class PaymentControllerTest {

    private MockMvc mockMvc;

    @Mock
    private StripeService stripeService;

    @InjectMocks
    private PaymentController controller;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(controller).build();
    }

    @Test
    void createCheckoutSession_ShouldReturnUrl_WhenSuccessful() throws Exception {
        String mockUrl = "https://checkout.stripe.com/pay/cs_test_123";
        when(stripeService.createCheckoutSession(anyLong(), anyString())).thenReturn(mockUrl);

        mockMvc.perform(post("/api/payments/create-checkout-session")
                        .param("formationId", "1")
                        .param("email", "student@esprit.tn"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.url").value(mockUrl));
    }

    @Test
    void createCheckoutSession_ShouldReturnError_WhenStripeException() throws Exception {
        when(stripeService.createCheckoutSession(anyLong(), anyString()))
                .thenThrow(new StripeException("Stripe Error", "id", "code", 500) {});

        mockMvc.perform(post("/api/payments/create-checkout-session")
                        .param("formationId", "1")
                        .param("email", "student@esprit.tn"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").value(org.hamcrest.Matchers.containsString("Stripe Error")));
    }

    @Test
    void confirmPayment_ShouldReturnOk_WhenSuccessful() throws Exception {
        doNothing().when(stripeService).confirmPayment(anyString());

        mockMvc.perform(post("/api/payments/confirm")
                        .param("sessionId", "sess_123"))
                .andExpect(status().isOk());

        verify(stripeService, times(1)).confirmPayment("sess_123");
    }
}
