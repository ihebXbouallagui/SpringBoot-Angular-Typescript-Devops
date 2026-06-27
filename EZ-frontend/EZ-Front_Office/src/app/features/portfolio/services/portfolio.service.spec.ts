import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { PortfolioService } from './portfolio.service';
import { Visibility } from '../models/portfolio.models';

describe('PortfolioService', () => {
  let service: PortfolioService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [PortfolioService]
    });
    service = TestBed.inject(PortfolioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should be created', () => {
    expect(service).toBeTruthy();
  });

  it('should fetch learner certificates', () => {
    const dummyCertificates = [
      { id: 1, certificateTitle: 'Cert 1' },
      { id: 2, certificateTitle: 'Cert 2' }
    ];

    service.getLearnerCertificates(100).subscribe(certs => {
      expect(certs.length).toBe(2);
      expect(certs).toEqual(dummyCertificates as any);
    });

    const req = httpMock.expectOne('http://localhost:8086/api/portfolio/100/certificates');
    expect(req.request.method).toBe('GET');
    req.flush(dummyCertificates);
  });

  it('should update visibility', () => {
    const dummyResponse = { id: 1, visibility: Visibility.PUBLIC };
    const payload = { visibility: Visibility.PUBLIC };

    service.updateVisibility(1, 100, payload).subscribe(res => {
      expect(res.visibility).toBe(Visibility.PUBLIC);
    });

    const req = httpMock.expectOne(request => 
      request.url === 'http://localhost:8086/api/portfolio/certificates/1/visibility' &&
      request.params.get('learnerId') === '100'
    );
    expect(req.request.method).toBe('PUT');
    req.flush(dummyResponse);
  });

  it('should generate share link', () => {
    const dummyResponse = { shareToken: 'tok-123', shareUrl: 'http://link' };

    service.generateShareLink(1, 100).subscribe(res => {
      expect(res.shareToken).toBe('tok-123');
    });

    const req = httpMock.expectOne(request => 
      request.url === 'http://localhost:8086/api/portfolio/certificates/1/share' &&
      request.params.get('learnerId') === '100'
    );
    expect(req.request.method).toBe('POST');
    req.flush(dummyResponse);
  });
});
