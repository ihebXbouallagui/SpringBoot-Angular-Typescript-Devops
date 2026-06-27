package tn.esprit.certifications.core.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import tn.esprit.certifications.core.entity.Certification;

import java.time.LocalDate;

public class ExpiryAfterIssueValidator implements ConstraintValidator<ExpiryAfterIssue, Certification> {

    @Override
    public boolean isValid(Certification cert, ConstraintValidatorContext context) {
        if (cert == null) return true;
        LocalDate issue = cert.getIssueDate();
        LocalDate expiry = cert.getExpiryDate();
        if (issue == null || expiry == null) return true;
        return !expiry.isBefore(issue) && !expiry.equals(issue);
    }
}
