import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { JobOffersService } from './job-offers.service';
import { JobOffer } from './job-offers.model';

describe('JobOffersService', () => {
  let service: JobOffersService;
  let httpMock: HttpTestingController;
  const apiUrl = 'http://localhost:6010/joboffer';

  const mockJobOffer: JobOffer = {
    idJoboffer: 1,
    nameJoboffer: 'Développeur Java',
    descriptionOffer: 'Développeur Java Senior',
    contratTypeoffer: 'CDI',
    offerSalary: '3000',
    offerDate: '2026-04-01',
    deadlineOffer: '2026-05-01',
    skillsOffer: 'Java, Spring Boot, MySQL',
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
  };

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [JobOffersService]
    });
    service = TestBed.inject(JobOffersService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  describe('getAll', () => {
    it('should return an array of job offers', () => {
      const mockJobOffers: JobOffer[] = [mockJobOffer];

      service.getAll().subscribe(offers => {
        expect(offers).toEqual(mockJobOffers);
        expect(offers.length).toBe(1);
        expect(offers[0].nameJoboffer).toBe('Développeur Java');
      });

      const req = httpMock.expectOne(`${apiUrl}/all`);
      expect(req.request.method).toBe('GET');
      req.flush(mockJobOffers);
    });

    it('should return an empty array when no job offers exist', () => {
      service.getAll().subscribe(offers => {
        expect(offers).toEqual([]);
        expect(offers.length).toBe(0);
      });

      const req = httpMock.expectOne(`${apiUrl}/all`);
      req.flush([]);
    });

    it('should handle error when fetching all job offers', () => {
      service.getAll().subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(500);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/all`);
      req.flush('Server error', { status: 500, statusText: 'Internal Server Error' });
    });
  });

  describe('getById', () => {
    it('should return a single job offer by id', () => {
      service.getById(1).subscribe(offer => {
        expect(offer).toEqual(mockJobOffer);
        expect(offer.idJoboffer).toBe(1);
        expect(offer.nameJoboffer).toBe('Développeur Java');
      });

      const req = httpMock.expectOne(`${apiUrl}/1`);
      expect(req.request.method).toBe('GET');
      req.flush(mockJobOffer);
    });

    it('should handle error when job offer not found', () => {
      service.getById(999).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(404);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/999`);
      req.flush('Not found', { status: 404, statusText: 'Not Found' });
    });
  });

  describe('create', () => {
    it('should create a new job offer', () => {
      const newJobOffer: JobOffer = {
        nameJoboffer: 'Développeur Angular',
        descriptionOffer: 'Développeur Frontend',
        contratTypeoffer: 'CDD',
        offerSalary: '2500',
        offerDate: '2026-04-10',
        deadlineOffer: '2026-05-10',
        skillsOffer: 'Angular, TypeScript',
        offerStatus: 'ACTIVE'
      };

      service.create(newJobOffer).subscribe(offer => {
        expect(offer).toBeTruthy();
        expect(offer.nameJoboffer).toBe('Développeur Angular');
      });

      const req = httpMock.expectOne(`${apiUrl}/add`);
      expect(req.request.method).toBe('POST');
      expect(req.request.body).toEqual(newJobOffer);
      req.flush({ ...newJobOffer, idJoboffer: 2 });
    });

    it('should handle validation error when creating job offer', () => {
      const invalidJobOffer: JobOffer = {
        nameJoboffer: '',
        descriptionOffer: '',
        contratTypeoffer: '',
        offerSalary: '',
        offerDate: '',
        deadlineOffer: '',
        skillsOffer: '',
        offerStatus: ''
      };

      service.create(invalidJobOffer).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(400);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/add`);
      req.flush('Validation error', { status: 400, statusText: 'Bad Request' });
    });
  });

  describe('update', () => {
    it('should update an existing job offer', () => {
      const updatedJobOffer: JobOffer = {
        ...mockJobOffer,
        nameJoboffer: 'Développeur Java Senior',
        offerSalary: '3500'
      };

      service.update(1, updatedJobOffer).subscribe(offer => {
        expect(offer.nameJoboffer).toBe('Développeur Java Senior');
        expect(offer.offerSalary).toBe('3500');
      });

      const req = httpMock.expectOne(`${apiUrl}/update/1`);
      expect(req.request.method).toBe('PUT');
      expect(req.request.body).toEqual(updatedJobOffer);
      req.flush(updatedJobOffer);
    });

    it('should handle error when updating non-existent job offer', () => {
      service.update(999, mockJobOffer).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(404);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/update/999`);
      req.flush('Not found', { status: 404, statusText: 'Not Found' });
    });
  });

  describe('delete', () => {
    it('should delete a job offer', () => {
      service.delete(1).subscribe(response => {
        expect(response).toBeNull();
      });

      const req = httpMock.expectOne(`${apiUrl}/delete/1`);
      expect(req.request.method).toBe('DELETE');
      req.flush(null);
    });

    it('should handle error when deleting non-existent job offer', () => {
      service.delete(999).subscribe({
        next: () => fail('should have failed'),
        error: (error) => {
          expect(error.status).toBe(404);
        }
      });

      const req = httpMock.expectOne(`${apiUrl}/delete/999`);
      req.flush('Not found', { status: 404, statusText: 'Not Found' });
    });
  });
});
