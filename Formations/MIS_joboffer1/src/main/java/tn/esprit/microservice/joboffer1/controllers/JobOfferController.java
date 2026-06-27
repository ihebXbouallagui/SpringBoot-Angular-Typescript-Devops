package tn.esprit.microservice.joboffer1.controllers;

import org.springframework.web.bind.annotation.*;
import java.util.List;
import tn.esprit.microservice.joboffer1.entities.JobOffer;
import tn.esprit.microservice.joboffer1.services.JobOfferService;

@RestController
@RequestMapping("/joboffer")
public class JobOfferController {

    private final JobOfferService jobOfferService;

    public JobOfferController(JobOfferService jobOfferService) {
        this.jobOfferService = jobOfferService;
    }
    
    @PostMapping("/add")
    public JobOffer addJobOffer(@RequestBody JobOffer jobOffer) {
        return jobOfferService.addJobOffer(jobOffer);
    }
    
    @PutMapping("/update/{id}")
    public JobOffer updateJobOffer(@PathVariable Long id, @RequestBody JobOffer jobOffer) {
        return jobOfferService.updateJobOffer(id, jobOffer);
    }
    
    @DeleteMapping("/delete/{id}")
    public void deleteJobOffer(@PathVariable Long id) {
        jobOfferService.deleteJobOffer(id);
    }
    
    @GetMapping("/all")
    public List<JobOffer> getAllJobOffers() {
        return jobOfferService.getAllJobOffers();
    }
    
    @GetMapping("/{id}")
    public JobOffer getJobOfferById(@PathVariable Long id) {
        return jobOfferService.getJobOfferById(id);
    }
    
}
