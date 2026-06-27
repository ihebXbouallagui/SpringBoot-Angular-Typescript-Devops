package tn.esprit.portfolio.core.service;

public interface AccessLogService {

    void saveAccessLog(Long portfolioCertificateId, String ipAddress, String userAgent);

    long countViews(Long portfolioCertificateId);
}
