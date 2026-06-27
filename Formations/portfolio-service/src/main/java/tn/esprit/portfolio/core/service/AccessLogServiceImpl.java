package tn.esprit.portfolio.core.service;

import org.springframework.stereotype.Service;
import tn.esprit.portfolio.core.entity.ShareAccessLog;
import tn.esprit.portfolio.core.repository.ShareAccessLogRepository;

import java.time.LocalDateTime;

@Service
public class AccessLogServiceImpl implements AccessLogService {

    private final ShareAccessLogRepository shareAccessLogRepository;

    public AccessLogServiceImpl(ShareAccessLogRepository shareAccessLogRepository) {
        this.shareAccessLogRepository = shareAccessLogRepository;
    }

    @Override
    public void saveAccessLog(Long portfolioCertificateId, String ipAddress, String userAgent) {
        ShareAccessLog log = new ShareAccessLog();
        log.setPortfolioCertificateId(portfolioCertificateId);
        log.setAccessedAt(LocalDateTime.now());
        log.setIpAddress(ipAddress);
        log.setUserAgent(userAgent);
        shareAccessLogRepository.save(log);
    }

    @Override
    public long countViews(Long portfolioCertificateId) {
        return shareAccessLogRepository.countByPortfolioCertificateId(portfolioCertificateId);
    }
}
