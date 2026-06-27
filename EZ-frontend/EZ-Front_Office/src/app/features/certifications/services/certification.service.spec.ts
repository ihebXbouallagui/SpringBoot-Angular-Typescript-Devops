import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { CertificationService } from './certification.service';

describe('CertificationService', () => {
  let service: CertificationService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [CertificationService]
    });
    service = TestBed.inject(CertificationService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch all certifications', () => {
    const dummyCerts = [{ id: 1, name: 'Java' }];
    service.getAll().subscribe(certs => {
      expect(certs.length).toBe(1);
      expect(certs[0].name).toBe('Java');
    });

    const req = httpMock.expectOne('http://localhost:8082/api/certifications');
    expect(req.request.method).toBe('GET');
    req.flush(dummyCerts);
  });

  it('should fetch by public token', () => {
    const dummyCert = { id: 1, publicToken: 'tok-1' };
    service.getByPublicToken('tok-1').subscribe(cert => {
      expect(cert.publicToken).toBe('tok-1');
    });

    const req = httpMock.expectOne('http://localhost:8082/api/certifications/public/tok-1');
    expect(req.request.method).toBe('GET');
    req.flush(dummyCert);
  });
});
