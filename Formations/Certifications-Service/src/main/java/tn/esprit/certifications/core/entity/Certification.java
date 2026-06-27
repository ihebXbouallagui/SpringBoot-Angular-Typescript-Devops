package tn.esprit.certifications.core.entity;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import tn.esprit.certifications.core.validation.ExpiryAfterIssue;

import java.time.LocalDate;

@Entity
@Table(name = "certifications")
@ExpiryAfterIssue
public class Certification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "Name is mandatory")
    @Size(max = 255, message = "Name must be at most 255 characters")
    private String name;

    @Size(max = 1000, message = "Description must be at most 1000 characters")
    private String description;

    @Pattern(regexp = "^(|\\d+(\\.\\d+)*)$", message = "Version must follow format X.Y.Z (e.g. 1.0, 2.1.3)")
    @Size(max = 100, message = "Version must be at most 100 characters")
    private String version;

    /**
     * Number of days the certification is valid starting from the issue date.
     */
    @Min(value = 1, message = "Validity days must be at least 1")
    private Integer validityDays;

    /**
     * Date when the certification was issued.
     */
    private LocalDate issueDate;

    /**
     * Date when the certification expires.
     */
    private LocalDate expiryDate;

    /**
     * Optional contact email for notification purposes.
     */
    @Email(message = "Owner email must be a valid email address")
    private String ownerEmail;

    /**
     * Public token used to verify a certification via QR code / public URL.
     */
    @Column(unique = true)
    private String publicToken;

    /**
     * Document version; auto-incremented on each update (versioning).
     */
    @Column(name = "document_version")
    private Integer documentVersion;

    /**
     * Optional quiz configuration per certification.
     * When null, default backend/front-end rules are applied.
     */

    /**
     * Time limit in minutes for the quiz (front-end timer).
     */
    @Column(name = "quiz_time_limit_minutes")
    private Integer quizTimeLimitMinutes;

    /**
     * Pass threshold in percentage (0-100). If null, default 80% is used.
     */
    @Column(name = "quiz_pass_threshold")
    private Double quizPassThreshold;

    /**
     * Maximum number of quiz attempts allowed per user for this certification.
     * If null, unlimited attempts.
     */
    @Column(name = "quiz_max_attempts")
    private Integer quizMaxAttempts;

    /**
     * Cooldown in minutes between failed quiz attempts for a user.
     * If null, no cooldown is enforced.
     */
    @Column(name = "quiz_cooldown_minutes")
    private Integer quizCooldownMinutes;

    /**
     * If true (or null), renewal requires having passed the quiz.
     * If false, renewal can be done without quiz validation.
     */
    @Column(name = "require_quiz_for_renewal")
    private Boolean requireQuizForRenewal;

    /**
     * Price of the certification for learners.
     */
    @Min(value = 0, message = "Price must be at least 0")
    private Double price;

    /**
     * Mark as premium to display special badges.
     */
    private Boolean isPremium;

    public Certification() {
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getVersion() {
        return version;
    }

    public void setVersion(String version) {
        this.version = version;
    }

    public Integer getValidityDays() {
        return validityDays;
    }

    public void setValidityDays(Integer validityDays) {
        this.validityDays = validityDays;
    }

    public LocalDate getIssueDate() {
        return issueDate;
    }

    public void setIssueDate(LocalDate issueDate) {
        this.issueDate = issueDate;
    }

    public LocalDate getExpiryDate() {
        return expiryDate;
    }

    public void setExpiryDate(LocalDate expiryDate) {
        this.expiryDate = expiryDate;
    }

    public String getOwnerEmail() {
        return ownerEmail;
    }

    public void setOwnerEmail(String ownerEmail) {
        this.ownerEmail = ownerEmail;
    }

    public String getPublicToken() {
        return publicToken;
    }

    public void setPublicToken(String publicToken) {
        this.publicToken = publicToken;
    }

    public Integer getDocumentVersion() {
        return documentVersion;
    }

    public void setDocumentVersion(Integer documentVersion) {
        this.documentVersion = documentVersion;
    }

    public Integer getQuizTimeLimitMinutes() {
        return quizTimeLimitMinutes;
    }

    public void setQuizTimeLimitMinutes(Integer quizTimeLimitMinutes) {
        this.quizTimeLimitMinutes = quizTimeLimitMinutes;
    }

    public Double getQuizPassThreshold() {
        return quizPassThreshold;
    }

    public void setQuizPassThreshold(Double quizPassThreshold) {
        this.quizPassThreshold = quizPassThreshold;
    }

    public Integer getQuizMaxAttempts() {
        return quizMaxAttempts;
    }

    public void setQuizMaxAttempts(Integer quizMaxAttempts) {
        this.quizMaxAttempts = quizMaxAttempts;
    }

    public Integer getQuizCooldownMinutes() {
        return quizCooldownMinutes;
    }

    public void setQuizCooldownMinutes(Integer quizCooldownMinutes) {
        this.quizCooldownMinutes = quizCooldownMinutes;
    }

    public Boolean getRequireQuizForRenewal() {
        return requireQuizForRenewal;
    }

    public void setRequireQuizForRenewal(Boolean requireQuizForRenewal) {
        this.requireQuizForRenewal = requireQuizForRenewal;
    }

    public Double getPrice() {
        return price;
    }

    public void setPrice(Double price) {
        this.price = price;
    }

    public Boolean getIsPremium() {
        return isPremium;
    }

    public void setIsPremium(Boolean isPremium) {
        this.isPremium = isPremium;
    }
}

