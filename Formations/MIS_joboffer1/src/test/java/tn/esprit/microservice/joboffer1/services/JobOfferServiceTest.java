package tn.esprit.microservice.joboffer1.services;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tn.esprit.microservice.joboffer1.entities.Company;
import tn.esprit.microservice.joboffer1.entities.JobOffer;
import tn.esprit.microservice.joboffer1.entities.OfferStatus;
import tn.esprit.microservice.joboffer1.repositories.JobOfferRepository;

import java.util.Arrays;
import java.util.Date;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobOfferServiceTest {

    @Mock
    private JobOfferRepository jobOfferRepository;

    @InjectMocks
    private JobOfferService jobOfferService;

    private JobOffer jobOffer;
    private Company company;

    @BeforeEach
    void setUp() {
        company = new Company();
        company.setIdCompany(1L);
        company.setNameCompany("Tech Corp");
        company.setCityCompany("Tunis");

        jobOffer = new JobOffer();
        jobOffer.setIdJoboffer(1L);
        jobOffer.setNameJoboffer("Développeur Java");
        jobOffer.setDescriptionOffer("Développeur Java Senior");
        jobOffer.setContratTypeoffer("CDI");
        jobOffer.setOfferSalary("3000");
        jobOffer.setOfferDate(new Date());
        jobOffer.setDeadlineOffer(new Date(System.currentTimeMillis() + 2592000000L));
        jobOffer.setSkillsOffer("Java, Spring Boot, MySQL");
        jobOffer.setPostulationNumber(0L);
        jobOffer.setOfferStatus(OfferStatus.ACTIVE);
        jobOffer.setCompany(company);
    }

    @Test
    void testAddJobOffer_Success() {
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);

        JobOffer result = jobOfferService.addJobOffer(jobOffer);

        assertNotNull(result);
        assertEquals("Développeur Java", result.getNameJoboffer());
        assertEquals("3000", result.getOriginalSalary());
        verify(jobOfferRepository, atLeastOnce()).save(any(JobOffer.class));
    }

    @Test
    void testAddJobOffer_SetsOriginalSalary() {
        JobOffer newOffer = new JobOffer();
        newOffer.setOfferSalary("2500");
        
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(newOffer);

        JobOffer result = jobOfferService.addJobOffer(newOffer);

        assertEquals("2500", result.getOriginalSalary());
        verify(jobOfferRepository, atLeastOnce()).save(any(JobOffer.class));
    }

    @Test
    void testGetAllJobOffers_Success() {
        List<JobOffer> jobOffers = Arrays.asList(jobOffer);
        when(jobOfferRepository.findAll()).thenReturn(jobOffers);

        List<JobOffer> result = jobOfferService.getAllJobOffers();

        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals("Développeur Java", result.get(0).getNameJoboffer());
        verify(jobOfferRepository, times(1)).findAll();
    }

    @Test
    void testGetAllJobOffers_EmptyList() {
        when(jobOfferRepository.findAll()).thenReturn(Arrays.asList());

        List<JobOffer> result = jobOfferService.getAllJobOffers();

        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(jobOfferRepository, times(1)).findAll();
    }

    @Test
    void testGetJobOfferById_Success() {
        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));

        JobOffer result = jobOfferService.getJobOfferById(1L);

        assertNotNull(result);
        assertEquals(1L, result.getIdJoboffer());
        assertEquals("Développeur Java", result.getNameJoboffer());
        verify(jobOfferRepository, times(1)).findById(1L);
    }

    @Test
    void testGetJobOfferById_NotFound() {
        when(jobOfferRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            jobOfferService.getJobOfferById(999L);
        });

        assertEquals("JobOffer not found with id: 999", exception.getMessage());
        verify(jobOfferRepository, times(1)).findById(999L);
    }

    @Test
    void testUpdateJobOffer_Success() {
        JobOffer updatedOffer = new JobOffer();
        updatedOffer.setNameJoboffer("Développeur Java Senior");
        updatedOffer.setDescriptionOffer("Description mise à jour");
        updatedOffer.setContratTypeoffer("CDI");
        updatedOffer.setOfferDate(new Date());
        updatedOffer.setDeadlineOffer(new Date(System.currentTimeMillis() + 5184000000L));
        updatedOffer.setSkillsOffer("Java, Spring Boot, Docker");
        updatedOffer.setPostulationNumber(5L);
        updatedOffer.setOfferStatus(OfferStatus.ACTIVE);
        updatedOffer.setCompany(company);

        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);

        JobOffer result = jobOfferService.updateJobOffer(1L, updatedOffer);

        assertNotNull(result);
        assertEquals("Développeur Java Senior", result.getNameJoboffer());
        assertEquals("Description mise à jour", result.getDescriptionOffer());
        verify(jobOfferRepository, times(1)).findById(1L);
        verify(jobOfferRepository, atLeastOnce()).save(any(JobOffer.class));
    }

    @Test
    void testUpdateJobOffer_NotFound() {
        when(jobOfferRepository.findById(999L)).thenReturn(Optional.empty());

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            jobOfferService.updateJobOffer(999L, jobOffer);
        });

        assertEquals("JobOffer not found with id: 999", exception.getMessage());
        verify(jobOfferRepository, times(1)).findById(999L);
        verify(jobOfferRepository, never()).save(any(JobOffer.class));
    }

    @Test
    void testDeleteJobOffer_Success() {
        when(jobOfferRepository.existsById(1L)).thenReturn(true);
        doNothing().when(jobOfferRepository).deleteById(1L);

        assertDoesNotThrow(() -> jobOfferService.deleteJobOffer(1L));

        verify(jobOfferRepository, times(1)).existsById(1L);
        verify(jobOfferRepository, times(1)).deleteById(1L);
    }

    @Test
    void testDeleteJobOffer_NotFound() {
        when(jobOfferRepository.existsById(999L)).thenReturn(false);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> {
            jobOfferService.deleteJobOffer(999L);
        });

        assertEquals("JobOffer not found with id: 999", exception.getMessage());
        verify(jobOfferRepository, times(1)).existsById(999L);
        verify(jobOfferRepository, never()).deleteById(anyLong());
    }

    @Test
    void testSalaryIncrease_WhenPostulationsLessThan3() {
        jobOffer.setPostulationNumber(2L);
        jobOffer.setOfferSalary("3000");
        jobOffer.setOriginalSalary("3000");

        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);
        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));

        JobOffer result = jobOfferService.getJobOfferById(1L);

        verify(jobOfferRepository, atLeastOnce()).save(any(JobOffer.class));
    }

    @Test
    void testSalaryReset_WhenPostulations3OrMore() {
        jobOffer.setPostulationNumber(5L);
        jobOffer.setOfferSalary("3600");
        jobOffer.setOriginalSalary("3000");
        jobOffer.setSalaryIncreased(true);

        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);
        when(jobOfferRepository.findById(1L)).thenReturn(Optional.of(jobOffer));

        JobOffer result = jobOfferService.getJobOfferById(1L);

        verify(jobOfferRepository, atLeastOnce()).save(any(JobOffer.class));
    }

    @Test
    void testAddJobOffer_WithNullPostulationNumber() {
        jobOffer.setPostulationNumber(null);
        
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);

        JobOffer result = jobOfferService.addJobOffer(jobOffer);

        assertNotNull(result);
        verify(jobOfferRepository, times(1)).save(any(JobOffer.class));
    }

    @Test
    void testAddJobOffer_WithInvalidSalaryFormat() {
        jobOffer.setOfferSalary("Invalid");
        
        when(jobOfferRepository.save(any(JobOffer.class))).thenReturn(jobOffer);

        JobOffer result = jobOfferService.addJobOffer(jobOffer);

        assertNotNull(result);
        assertEquals("Invalid", result.getOfferSalary());
        verify(jobOfferRepository, times(1)).save(any(JobOffer.class));
    }
}
