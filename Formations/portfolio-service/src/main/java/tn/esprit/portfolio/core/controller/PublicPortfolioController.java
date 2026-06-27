package tn.esprit.portfolio.core.controller;

import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.esprit.portfolio.core.dto.PublicCertificateResponseDto;
import tn.esprit.portfolio.core.service.ShareService;

@RestController
@RequestMapping("/api/public/certificates")
public class PublicPortfolioController {

    private final ShareService shareService;

    public PublicPortfolioController(ShareService shareService) {
        this.shareService = shareService;
    }

    @GetMapping("/share/{token}")
    public ResponseEntity<PublicCertificateResponseDto> getPublicCertificateByToken(
            @PathVariable String token,
            HttpServletRequest request) {
        String ipAddress = request.getRemoteAddr();
        String userAgent = request.getHeader("User-Agent");
        return ResponseEntity.ok(shareService.getPublicCertificateByToken(token, ipAddress, userAgent));
    }
}
