import { ComponentFixture, TestBed } from '@angular/core/testing';
import { PortfolioManagementComponent } from './portfolio-management.component';
import { AdminPortfolioService } from '../services/admin-portfolio.service';
import { of } from 'rxjs';
import { FormsModule } from '@angular/forms';
import { HttpClientTestingModule } from '@angular/common/http/testing';
import { RouterTestingModule } from '@angular/router/testing';

describe('PortfolioManagementComponent', () => {
  let component: PortfolioManagementComponent;
  let fixture: ComponentFixture<PortfolioManagementComponent>;
  let adminServiceSpy: jasmine.SpyObj<AdminPortfolioService>;

  const mockPortfolios = [
    { id: 1, certificateTitle: 'Java Master', learnerId: 100, visibility: 'PUBLIC', archived: false, featured: true },
    { id: 2, certificateTitle: 'Angular', learnerId: 101, visibility: 'PRIVATE', archived: true, featured: false }
  ];

  const mockStats = {
    total: 2,
    active: 1,
    archived: 1,
    public: 1,
    featured: 1,
    activeShares: 1,
    totalViews: 100,
    topViewed: []
  };

  beforeEach(async () => {
    adminServiceSpy = jasmine.createSpyObj('AdminPortfolioService', ['getAllPortfolios', 'getStats', 'updateMetadata', 'archivePortfolio', 'restorePortfolio']);

    await TestBed.configureTestingModule({
      imports: [PortfolioManagementComponent, FormsModule, HttpClientTestingModule, RouterTestingModule],
      providers: [
        { provide: AdminPortfolioService, useValue: adminServiceSpy }
      ]
    }).compileComponents();

    adminServiceSpy.getAllPortfolios.and.returnValue(of(mockPortfolios as any));
    adminServiceSpy.getStats.and.returnValue(of(mockStats as any));

    fixture = TestBed.createComponent(PortfolioManagementComponent);
    component = fixture.componentInstance;
    fixture.detectChanges();
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load portfolios and stats on init', () => {
    expect(adminServiceSpy.getAllPortfolios).toHaveBeenCalled();
    expect(adminServiceSpy.getStats).toHaveBeenCalled();
    expect(component.portfolios.length).toBe(2);
    expect(component.stats?.total).toBe(2);
  });

  it('should filter by search term', () => {
    component.searchTerm = 'Java';
    component.applyFiltersAndSort();
    expect(component.filteredPortfolios.length).toBe(1);
    expect(component.filteredPortfolios[0].certificateTitle).toBe('Java Master');
  });

  it('should open and close detail panel', () => {
    component.openDetail(mockPortfolios[0] as any);
    expect(component.selectedPortfolio).toEqual(mockPortfolios[0] as any);
    expect(component.editableMetadata?.visibility).toBe('PUBLIC');

    component.closeDetail();
    expect(component.selectedPortfolio).toBeNull();
  });

  it('should call updateMetadata when saving', () => {
    component.openDetail(mockPortfolios[0] as any);
    adminServiceSpy.updateMetadata.and.returnValue(of(mockPortfolios[0] as any));

    component.saveMetadata();

    expect(adminServiceSpy.updateMetadata).toHaveBeenCalled();
    expect(component.successMessage).toBe('Entrée mise à jour avec succès.');
  });
});
