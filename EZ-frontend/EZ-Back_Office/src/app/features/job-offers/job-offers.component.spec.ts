import { ComponentFixture, TestBed } from '@angular/core/testing';
import { Router } from '@angular/router';
import { of, throwError } from 'rxjs';
import { JobOffersComponent } from './job-offers.component';
import { JobOffersService } from './job-offers.service';
import { JobOffer } from './job-offers.model';

describe('JobOffersComponent', () => {
  let component: JobOffersComponent;
  let fixture: ComponentFixture<JobOffersComponent>;
  let mockJobOffersService: jasmine.SpyObj<JobOffersService>;
  let mockRouter: jasmine.SpyObj<Router>;

  const mockJobOffers: JobOffer[] = [
    {
      idJoboffer: 1,
      nameJoboffer: 'Développeur Java',
      descriptionOffer: 'Développeur Java Senior',
      contratTypeoffer: 'CDI',
      offerSalary: '3000',
      offerDate: '2026-04-01',
      deadlineOffer: '2026-05-01',
      skillsOffer: 'Java, Spring Boot',
      postulationNumber: 5,
      offerStatus: 'ACTIVE',
      company: {
        idCompany: 1,
        nameCompany: 'Tech Corp',
        cityCompany: 'Tunis',
        emailCompany: 'contact@techcorp.com',
        phoneCompany: '12345678',
        locationCompany: 'https://maps.google.com/?q=36.8065,10.1815',
        latitude: 36.8065,
        longitude: 10.1815
      }
    },
    {
      idJoboffer: 2,
      nameJoboffer: 'Développeur Angular',
      descriptionOffer: 'Développeur Frontend',
      contratTypeoffer: 'CDD',
      offerSalary: '2500',
      offerDate: '2026-04-05',
      deadlineOffer: '2026-05-05',
      skillsOffer: 'Angular, TypeScript',
      postulationNumber: 3,
      offerStatus: 'ACTIVE',
      company: {
        idCompany: 2,
        nameCompany: 'Web Solutions',
        cityCompany: 'Sfax',
        emailCompany: 'info@websolutions.com',
        phoneCompany: '87654321',
        locationCompany: 'https://maps.google.com/?q=34.7406,10.7603',
        latitude: 34.7406,
        longitude: 10.7603
      }
    }
  ];

  beforeEach(async () => {
    mockJobOffersService = jasmine.createSpyObj('JobOffersService', ['getAll', 'delete']);
    mockRouter = jasmine.createSpyObj('Router', ['navigate']);

    await TestBed.configureTestingModule({
      imports: [JobOffersComponent],
      providers: [
        { provide: JobOffersService, useValue: mockJobOffersService },
        { provide: Router, useValue: mockRouter }
      ]
    }).compileComponents();

    fixture = TestBed.createComponent(JobOffersComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  describe('loadJobOffers', () => {
    it('should load job offers successfully', () => {
      mockJobOffersService.getAll.and.returnValue(of(mockJobOffers));

      component.loadJobOffers();

      expect(mockJobOffersService.getAll).toHaveBeenCalled();
      expect(component.jobOffers.length).toBe(2);
      expect(component.filteredJobOffers.length).toBe(2);
      expect(component.jobOffers[0].nameJoboffer).toBe('Développeur Java');
    });

    it('should handle empty job offers list', () => {
      mockJobOffersService.getAll.and.returnValue(of([]));

      component.loadJobOffers();

      expect(component.jobOffers.length).toBe(0);
      expect(component.filteredJobOffers.length).toBe(0);
    });

    it('should handle error when loading job offers', () => {
      mockJobOffersService.getAll.and.returnValue(throwError(() => new Error('Server error')));

      component.loadJobOffers();

      expect(component.jobOffers.length).toBe(0);
      expect(component.filteredJobOffers.length).toBe(0);
    });
  });

  describe('onSearchChange', () => {
    beforeEach(() => {
      component.jobOffers = mockJobOffers;
      component.filteredJobOffers = [...mockJobOffers];
    });

    it('should filter job offers by name', () => {
      component.searchTerm = 'Java';
      component.onSearchChange();

      expect(component.filteredJobOffers.length).toBe(1);
      expect(component.filteredJobOffers[0].nameJoboffer).toBe('Développeur Java');
    });

    it('should return all job offers when search term is empty', () => {
      component.searchTerm = '';
      component.onSearchChange();

      expect(component.filteredJobOffers.length).toBe(2);
    });

    it('should return empty array when no match found', () => {
      component.searchTerm = 'Python';
      component.onSearchChange();

      expect(component.filteredJobOffers.length).toBe(0);
    });

    it('should be case insensitive', () => {
      component.searchTerm = 'angular';
      component.onSearchChange();

      expect(component.filteredJobOffers.length).toBe(1);
      expect(component.filteredJobOffers[0].nameJoboffer).toBe('Développeur Angular');
    });
  });

  describe('getTotalApplicants', () => {
    it('should calculate total applicants correctly', () => {
      component.jobOffers = mockJobOffers;

      const total = component.getTotalApplicants();

      expect(total).toBe(8); // 5 + 3
    });

    it('should return 0 when no job offers exist', () => {
      component.jobOffers = [];

      const total = component.getTotalApplicants();

      expect(total).toBe(0);
    });

    it('should handle null postulation numbers', () => {
      component.jobOffers = [
        { ...mockJobOffers[0], postulationNumber: null }
      ];

      const total = component.getTotalApplicants();

      expect(total).toBe(0);
    });
  });

  describe('getStatusClass', () => {
    it('should return correct class for ACTIVE status', () => {
      expect(component.getStatusClass('ACTIVE')).toBe('status-active');
    });

    it('should return correct class for CLOSED status', () => {
      expect(component.getStatusClass('CLOSED')).toBe('status-closed');
    });

    it('should return correct class for PENDING status', () => {
      expect(component.getStatusClass('PENDING')).toBe('status-pending');
    });

    it('should return empty string for unknown status', () => {
      expect(component.getStatusClass('UNKNOWN')).toBe('');
    });
  });

  describe('getStatusText', () => {
    it('should return correct text for ACTIVE status', () => {
      expect(component.getStatusText('ACTIVE')).toBe('Actif');
    });

    it('should return correct text for CLOSED status', () => {
      expect(component.getStatusText('CLOSED')).toBe('Fermé');
    });

    it('should return correct text for PENDING status', () => {
      expect(component.getStatusText('PENDING')).toBe('En attente');
    });

    it('should return original status for unknown status', () => {
      expect(component.getStatusText('UNKNOWN')).toBe('UNKNOWN');
    });
  });

  describe('navigation methods', () => {
    it('should navigate to add job offer page', () => {
      component.navigateToAdd();

      expect(mockRouter.navigate).toHaveBeenCalledWith(['/job-offers/add']);
    });

    it('should navigate to postulations page', () => {
      component.navigateToPostulations();

      expect(mockRouter.navigate).toHaveBeenCalledWith(['/postulations']);
    });

    it('should navigate to edit job offer page', () => {
      component.editJobOffer(1);

      expect(mockRouter.navigate).toHaveBeenCalledWith(['/job-offers/edit', 1]);
    });

    it('should not navigate when id is undefined', () => {
      component.editJobOffer(undefined);

      expect(mockRouter.navigate).not.toHaveBeenCalled();
    });

    it('should navigate to view job offer page', () => {
      component.viewJobOffer(1);

      expect(mockRouter.navigate).toHaveBeenCalledWith(['/job-offers/view', 1]);
    });
  });

  describe('deleteJobOffer', () => {
    it('should delete job offer when confirmed', () => {
      spyOn(window, 'confirm').and.returnValue(true);
      spyOn(window, 'alert');
      mockJobOffersService.delete.and.returnValue(of(void 0));
      mockJobOffersService.getAll.and.returnValue(of(mockJobOffers));

      component.deleteJobOffer(1);

      expect(window.confirm).toHaveBeenCalled();
      expect(mockJobOffersService.delete).toHaveBeenCalledWith(1);
      expect(window.alert).toHaveBeenCalledWith('Offre supprimée avec succès');
    });

    it('should not delete when cancelled', () => {
      spyOn(window, 'confirm').and.returnValue(false);

      component.deleteJobOffer(1);

      expect(mockJobOffersService.delete).not.toHaveBeenCalled();
    });

    it('should handle error when deleting', () => {
      spyOn(window, 'confirm').and.returnValue(true);
      spyOn(window, 'alert');
      mockJobOffersService.delete.and.returnValue(throwError(() => new Error('Delete failed')));

      component.deleteJobOffer(1);

      expect(window.alert).toHaveBeenCalledWith('Erreur lors de la suppression de l\'offre');
    });

    it('should not delete when id is undefined', () => {
      component.deleteJobOffer(undefined);

      expect(mockJobOffersService.delete).not.toHaveBeenCalled();
    });
  });
});
