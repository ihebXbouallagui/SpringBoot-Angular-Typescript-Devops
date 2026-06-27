package tn.esprit.certifications.core.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ExpiryAfterIssueValidator.class)
@Documented
public @interface ExpiryAfterIssue {

    String message() default "Date d'expiration doit être postérieure à la date d'émission";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};
}
