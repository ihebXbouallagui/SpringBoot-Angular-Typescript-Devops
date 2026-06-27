package tn.esprit.portfolio.core.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import tn.esprit.portfolio.core.entity.CertificateStatus;

import java.time.LocalDate;

public class SyncCertificateDto {

    @NotNull(message = "Learner id is mandatory")
    private Long learnerId;

    private String learnerName;

    @NotNull(message = "Certificate id is mandatory")
    private Long certificateId;

    @NotBlank(message = "Certificate title is mandatory")
    private String certificateTitle;

    @NotBlank(message = "Course title is mandatory")
    private String courseTitle;

    @NotNull(message = "Issue date is mandatory")
    private LocalDate issueDate;

    @NotNull(message = "Certificate status is mandatory")
    private CertificateStatus certificateStatus;

    public Long getLearnerId() { return learnerId; }
    public void setLearnerId(Long learnerId) { this.learnerId = learnerId; }
    public String getLearnerName() { return learnerName; }
    public void setLearnerName(String learnerName) { this.learnerName = learnerName; }
    public Long getCertificateId() { return certificateId; }
    public void setCertificateId(Long certificateId) { this.certificateId = certificateId; }
    public String getCertificateTitle() { return certificateTitle; }
    public void setCertificateTitle(String certificateTitle) { this.certificateTitle = certificateTitle; }
    public String getCourseTitle() { return courseTitle; }
    public void setCourseTitle(String courseTitle) { this.courseTitle = courseTitle; }
    public LocalDate getIssueDate() { return issueDate; }
    public void setIssueDate(LocalDate issueDate) { this.issueDate = issueDate; }
    public CertificateStatus getCertificateStatus() { return certificateStatus; }
    public void setCertificateStatus(CertificateStatus certificateStatus) { this.certificateStatus = certificateStatus; }
}
