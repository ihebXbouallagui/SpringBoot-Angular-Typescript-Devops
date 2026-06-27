package tn.esprit.training.Clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "avis-service")
public interface AvisClient {

    @GetMapping("/api/public/enrollments/check")
    boolean isEnrolled(@RequestParam("email") String email, @RequestParam("formationId") Long formationId);
}
