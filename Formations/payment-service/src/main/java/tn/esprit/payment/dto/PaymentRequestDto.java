package tn.esprit.payment.dto;

import lombok.Data;

@Data
public class PaymentRequestDto {
    private Long learnerId;
    private Long certificationId;
    private String certificationName;
    private Double price;
}
