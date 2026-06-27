package tn.esprit.avis.Clients;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.Map;

@FeignClient(name = "training-service")
public interface TrainingClient {

    @GetMapping("/api/formations/{id}")
    Map<String, Object> getFormationById(@PathVariable("id") Long id);
}
