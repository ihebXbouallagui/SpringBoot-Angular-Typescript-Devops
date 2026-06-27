package tn.esprit.microservice.joboffer1.services;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.microservice.joboffer1.entities.Company;
import tn.esprit.microservice.joboffer1.repositories.CompanyRepository;

import java.util.List;

@Service
@AllArgsConstructor
public class CompanyService {

    private final CompanyRepository companyRepository;


    public Company addCompany(Company company) {
        return companyRepository.save(company);
    }


    public Company updateCompany(Long id, Company company) {

        Company existingCompany = companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));

        existingCompany.setNameCompany(company.getNameCompany());
        existingCompany.setCityCompany(company.getCityCompany());
        existingCompany.setEmailCompany(company.getEmailCompany());
        existingCompany.setPhoneCompany(company.getPhoneCompany());
        existingCompany.setLocationCompany(company.getLocationCompany());
        existingCompany.setLatitude(company.getLatitude());
        existingCompany.setLongitude(company.getLongitude());

        return companyRepository.save(existingCompany);
    }


    public void deleteCompany(Long id) {

        if (!companyRepository.existsById(id)) {
            throw new RuntimeException("Company not found with id: " + id);
        }

        Company company = companyRepository.findById(id).get();
        
        // Check if company has job offers
        if (company.getJobOffers() != null && !company.getJobOffers().isEmpty()) {
            throw new RuntimeException("Cannot delete company with existing job offers. Please delete or reassign the job offers first.");
        }

        companyRepository.deleteById(id);
    }


    public List<Company> getAllCompanies() {
        return companyRepository.findAll();
    }

    public List<Company> getAllCompaniesWithJobOffers() {
        List<Company> companies = companyRepository.findAll();
        // Force loading of jobOffers for each company
        companies.forEach(company -> {
            if (company.getJobOffers() != null) {
                company.getJobOffers().size();
            }
        });
        return companies;
    }

    
    public Company getCompanyById(Long id) {
        return companyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Company not found with id: " + id));
    }
}
