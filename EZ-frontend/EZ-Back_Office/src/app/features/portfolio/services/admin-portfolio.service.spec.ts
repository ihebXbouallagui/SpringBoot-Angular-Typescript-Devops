import { TestBed } from '@angular/core/testing';
import { HttpClientTestingModule, HttpTestingController } from '@angular/common/http/testing';
import { AdminPortfolioService } from './admin-portfolio.service';

describe('AdminPortfolioService', () => {
  let service: AdminPortfolioService;
  let httpMock: HttpTestingController;

  beforeEach(() => {
    TestBed.configureTestingModule({
      imports: [HttpClientTestingModule],
      providers: [AdminPortfolioService]
    });
    service = TestBed.inject(AdminPortfolioService);
    httpMock = TestBed.inject(HttpTestingController);
  });

  afterEach(() => {
    httpMock.verify();
  });

  it('should fetch all portfolios', () => {
    const dummyPortfolios = [{ id: 1, learnerName: 'Learner 1' }];
    service.getAllPortfolios().subscribe(p => {
      expect(p.length).toBe(1);
      expect(p[0].learnerName).toBe('Learner 1');
    });

    const req = httpMock.expectOne('http://localhost:8086/api/admin/portfolio');
    expect(req.request.method).toBe('GET');
    req.flush(dummyPortfolios);
  });

  it('should fetch admin stats', () => {
    const dummyStats = { total: 10, active: 8 };
    service.getStats().subscribe(stats => {
      expect(stats.total).toBe(10);
    });

    const req = httpMock.expectOne('http://localhost:8086/api/admin/portfolio/stats');
    expect(req.request.method).toBe('GET');
    req.flush(dummyStats);
  });

  it('should call manualCreate', () => {
    const payload: any = { learnerId: 1, certificateTitle: 'New Cert' };
    const dummyResponse = { id: 1, ...payload };

    service.manualCreate(payload).subscribe(res => {
      expect(res.id).toBe(1);
    });

    const req = httpMock.expectOne('http://localhost:8086/api/admin/portfolio/manual-create');
    expect(req.request.method).toBe('POST');
    req.flush(dummyResponse);
  });
});
